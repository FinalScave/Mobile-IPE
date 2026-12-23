package com.rapid.framework.vfs;

import com.rapid.framework.vfs.local.LocalVirtualFileSystem;
import com.rapid.framework.vfs.jar.JarVirtualFileSystem;
import com.rapid.framework.vfs.text.TextVirtualFileSystem;
import com.rapid.framework.vfs.zip.ZipVirtualFileSystem;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public final class VirtualFileSystems {
    private static class Holder {
        final static VirtualFileSystems INSTANCE = new VirtualFileSystems();
    }

    public static VirtualFileSystems getInstance() {
        return Holder.INSTANCE;
    }

    private VirtualFileSystems() {
        addVirtualFileSystem(LocalVirtualFileSystem.getInstance());
        addVirtualFileSystem(ZipVirtualFileSystem.getInstance());
        addVirtualFileSystem(JarVirtualFileSystem.getInstance());
        addVirtualFileSystem(TextVirtualFileSystem.getInstance());
    }

    private final List<VirtualFileSystem> virtualFileSystems = new ArrayList<>();

    public void addVirtualFileSystem(VirtualFileSystem system) {
        virtualFileSystems.add(system);
    }

    public VirtualFileSystem getVirtualFileSystem(String protocol) {
        for (VirtualFileSystem system : virtualFileSystems) {
            if (system.getProtocol().equalsIgnoreCase(protocol)) {
                return system;
            }
        }
        return null;
    }

    public VirtualFile makeVirtualFile(String url) throws UnsupportedProtocolException {
        String protocol = VirtualFileSystem.getProtocolOfUrl(url);
        if (protocol == null) {
            throw new UnsupportedProtocolException("url must has protocol part");
        }
        VirtualFileSystem system = getVirtualFileSystem(protocol);
        if (system == null) {
            throw new UnsupportedProtocolException("protocol: " + protocol + " is invalid");
        }
        return system.makeVirtualFile(VirtualFileSystem.getPathOfUrl(url));
    }

    public VirtualFile makeVirtualFile(URI uri) throws UnsupportedProtocolException {
        String protocol = uri.getScheme();
        VirtualFileSystem system = getVirtualFileSystem(protocol);
        if (system == null) {
            throw new UnsupportedProtocolException("protocol: " + protocol + " is invalid");
        }
        return system.makeVirtualFile(uri);
    }
}
