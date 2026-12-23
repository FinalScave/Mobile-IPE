package com.rapid.program.impl.android.util;

import android.os.Build;

import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.android.OSUtils;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 插件动态链接库导出器
 * @author Scave
 */
public class PluginLibExtractor {

    /**
     * 导出APK的动态链接库
     * @param apkFile APK路径
     * @param libDir 导出文件夹
     * @throws IOException 导出失败时抛出该异常
     */
    public static void extractNativeLib(File apkFile, File libDir) throws IOException {
        if (!libDir.exists()) {
            libDir.mkdirs();
        }
        String defaultArch = "arm64-v8a";
        ZipFile zip = new ZipFile(apkFile);
        Map<String, List<ZipEntry>> archLibEntries = new HashMap<>();
        for (Enumeration<? extends ZipEntry> entries = zip.entries(); entries.hasMoreElements();) {
            ZipEntry entry = entries.nextElement();
            String name = entry.getName();
            if (name.startsWith("/")) {
                name = name.substring(1);
            }
            if (name.startsWith("lib/")) {
                if (entry.isDirectory()) {
                    continue;
                }
                int sp = name.indexOf('/', 4);
                String en2add;
                if (sp > 0) {
                    String osArch = name.substring(4, sp);
                    en2add = osArch.toLowerCase();
                } else {
                    en2add = defaultArch;
                }
                List<ZipEntry> ents = archLibEntries.get(en2add);
                if (ents == null) {
                    ents = new LinkedList<>();
                    archLibEntries.put(en2add, ents);
                }
                ents.add(entry);
            }
        }
        String arch = OSUtils.getSupportedABI();
        List<ZipEntry> libEntries = archLibEntries.get(arch.toLowerCase());
        if (libEntries == null) {
            String[] abis = Build.SUPPORTED_ABIS;
            for (String abi : abis) {
                libEntries = archLibEntries.get(abi);
                if (libEntries != null) {
                    break;
                }
            }
        }
        if (libEntries != null) {
            for (ZipEntry libEntry : libEntries) {
                String entryName = libEntry.getName();
                String pureName = entryName.substring(entryName.lastIndexOf('/') + 1);
                File libFile = new File(libDir, pureName);
                byte[] bytes = StreamUtils.readStreamBytes(zip.getInputStream(libEntry));
                FileUtils.writeFileBytes(bytes, libFile);
            }
        }
    }
}
