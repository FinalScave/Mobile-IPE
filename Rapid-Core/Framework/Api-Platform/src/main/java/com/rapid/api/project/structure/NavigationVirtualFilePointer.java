package com.rapid.api.project.structure;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.DelegateVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFilePointer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

public class NavigationVirtualFilePointer extends DelegateVirtualFile implements VirtualFilePointer {
    public String name;
    public Position position;

    public NavigationVirtualFilePointer(VirtualFile virtualFile, String name, Position position) {
        super(virtualFile);
        this.name = name;
        this.position = position;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VirtualFile getPointedFile() {
        return delegate;
    }
}
