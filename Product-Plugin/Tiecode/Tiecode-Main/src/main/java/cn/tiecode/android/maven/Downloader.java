package cn.tiecode.android.maven;

import com.rapid.util.file.FileUtils;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSink;
import okio.Okio;

public class Downloader {

    private LogListener logListener; // 日志监听器
    private File maven; // 本地仓库
    private final List<String> remotes; // 远程仓库列表
    private final OkHttpClient client;

    public Downloader() {
        this.remotes = new ArrayList<>();
        this.client = new OkHttpClient.Builder().build();
    }

    public File download(String groupId, String artifactId, String version) {
        File file = new File(maven, Node.getPath(groupId, artifactId, version, "jar"));

        if ("+".equals(version)) {
            // 最新版本，尝试查找最新版本
            File metaFile = new File(maven, groupId.replace(".", "/") + "/" + artifactId + "/maven-metadata.xml");
            if (!metaFile.exists() || metaFile.lastModified() < System.currentTimeMillis() - 24 * 60 * 60 * 1000) {
                // 文件不存在，或者超过24小时未更新，尝试下载
                downloadFile(groupId.replace(".", "/") + "/" + artifactId + "/maven-metadata.xml", metaFile, false);
            }

            List<ComparableVersion> versions = new ArrayList<>();
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document document = builder.parse(new InputSource(new StringReader(FileUtils.readFile(metaFile))));

                NodeList versionNodes = document.getElementsByTagName("versions");
                if (versionNodes.getLength() != 0) {
                    versionNodes = versionNodes.item(0).getChildNodes();
                    for (int i = 0; i < versionNodes.getLength(); i++) {
                        org.w3c.dom.Node node = versionNodes.item(i);
                        if ("version".equals(node.getNodeName())) {
                            versions.add(new ComparableVersion(node.getTextContent().trim()));
                        }
                    }
                    Collections.sort(versions);
                }

                if (!versions.isEmpty()) {
                    version = versions.get(versions.size() - 1).toString();
                }
            } catch (Exception e) {
                e("解析版本信息失败：" + e.getMessage());
                return null;
            }
        }

        if (!file.exists()) {
            // jar 不存在，尝试查找 aar
            file = new File(maven, Node.getPath(groupId, artifactId, version, "aar"));
        }

        if (file.exists()) {
            // 文件存在，直接返回
            return file;
        }

        File pomFile = new File(maven, Node.getPath(groupId, artifactId, version, "pom"));
        if (!pomFile.exists()) {
            // pom 不存在，尝试下载
            downloadFile(Node.getPath(groupId, artifactId, version, "pom"), pomFile, false);
            if (!pomFile.exists()) {
                return null;
            }
            downloadFile(Node.getPath(groupId, artifactId, version, "pom.sha1"), new File(pomFile.getParentFile(), pomFile.getName() + ".sha1"), false);
        }
        String packaging = "jar";
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(FileUtils.readFile(pomFile))));
            NodeList packagingNodes = document.getElementsByTagName("packaging");
            if (packagingNodes.getLength() != 0) {
                String type = packagingNodes.item(0).getTextContent().trim();
                if ("jar".equals(type) || "aar".equals(type)) {
                    packaging = type;
                }
            }
        } catch (Exception e) {
            e("解析 pom 文件失败：" + e.getMessage());
        }
        file = new File(maven, Node.getPath(groupId, artifactId, version, packaging));
        if (file.exists()) {
            // 文件存在，直接返回
            return file;
        }
        // 下载主包
        downloadFile(Node.getPath(groupId, artifactId, version, packaging), file, true);
        // 下载 sha1 文件
        downloadFile(Node.getPath(groupId, artifactId, version, packaging + ".sha1"), new File(file.getParentFile(), file.getName() + ".sha1"), false);
        return file;
    }

    public void setRemotes(List<String> remotes) {
        this.remotes.clear();
        this.remotes.addAll(remotes);
    }

    public void setMaven(File maven) {
        this.maven = maven;
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private void downloadFile(String path, File file, boolean notError) {
        File parent = file.getParentFile();
        if (parent == null) {
            if (!notError) e("不存在父级：" + file.getAbsolutePath());
            return;
        }
        // i("开始下载文件：" + path);
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        for (int i = 0; i < remotes.size(); i++) {
            String remote = remotes.get(i);
            if (!remote.endsWith("/")) {
                remote += "/";
            }
            String url = remote + path;
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("下载文件失败，链接：" + url + "，错误码：" + response.code());
                }

                // 确保目标目录存在
                if (!parent.exists() && !parent.mkdirs()) {
                    throw new RuntimeException("创建目录失败：" + parent.getAbsolutePath());
                }

                // 下载文件
                try (BufferedSink sink = Okio.buffer(Okio.sink(tmp))) {
                    try (ResponseBody body = response.body()) {
                        if (body == null) {
                            throw new RuntimeException("响应体为空");
                        }
                        sink.writeAll(body.source());
                    }
                }
                // 调整仓库顺序加速下次下载
                String current = remotes.remove(i);
                remotes.add(0, current);
                break; // 下载成功，跳出循环
            } catch (IOException e) {
                if (i == remotes.size() - 1) {
                    if (!notError) e(e.getMessage());
                    tmp.delete();
                    return; // 避免损坏文件
                } else {
                    if (!notError) w("下载文件失败，尝试下一个仓库：" + remotes.get(i + 1));
                }
            }
        }
        // 下载完成后，重命名临时文件到目标文件
        try {
            file.delete();
            tmp.renameTo(file);
            tmp.delete();
        } catch (Exception e) {
            if (!notError) e("替换文件失败：" + e.getMessage());
        }
    }

    private void i(String message) {
        if (logListener != null) {
            logListener.info(message);
        }
    }

    private void w(String message) {
        if (logListener != null) {
            logListener.warn(message);
        }
    }

    private void d(String message) {
        if (logListener != null) {
            logListener.debug(message);
        }
    }

    private void e(String message) {
        if (logListener != null) {
            logListener.error(message);
        }
    }

    public void setLogListener(LogListener l) {
        this.logListener = l;
    }

    public interface LogListener {

        void info(String message);
        void warn(String message);
        void debug(String message);
        void error(String message);

    }

}
