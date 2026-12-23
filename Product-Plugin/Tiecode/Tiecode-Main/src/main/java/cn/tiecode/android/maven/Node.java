package cn.tiecode.android.maven;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Node {

    public final String groupId; // 组织名
    public final String artifactId; // 项目名
    public final String version; // 版本
    public final String packaging; // 打包类型

    public final List<Node> parents = new ArrayList<>(); // 父节点列表
    public final List<Node> dependencies = new ArrayList<>(); // 子节点列表

    public Node(String groupId, String artifactId, String version, String packaging) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
        this.packaging = packaging;
    }

    public String getIdentifier() {
        return groupId + ":" + artifactId + ":" + version;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Node other = (Node) obj;
        return groupId.equals(other.groupId) && artifactId.equals(other.artifactId) && version.equals(other.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactId, version);
    }

    public static String getIdentifier(String groupId, String artifactId, String version) {
        return groupId + ":" + artifactId + ":" + version;
    }

    public static String getDirectory(String groupId, String artifactId, String version) {
        return groupId.replace('.', '/') + "/" + artifactId + "/" + version;
    }

    public static String getFile(String artifactId, String version, String packaging) {
        return artifactId + "-" + version + "." + packaging;
    }

    public static String getPath(String groupId, String artifactId, String version, String packaging) {
        return getDirectory(groupId, artifactId, version) + "/" + getFile(artifactId, version, packaging);
    }

    public static boolean isIdentifier(String identifier) {
        if (identifier == null || identifier.isEmpty()) return false;
        int left = identifier.indexOf(':');
        if (left < 0 || left == 0) return false;
        int right = identifier.lastIndexOf(':');
        return right > left && right < identifier.length() - 1 && right - left > 1;
    }

}
