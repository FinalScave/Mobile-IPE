package com.rapid.framework.vfs;

import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.text.StringUtils;

import java.io.IOException;

public abstract class AbstractVirtualFile implements VirtualFile {
    @Override
    public String getExtension() {
        return FileUtils.getFileExtension(getName());
    }

    @Override
    public String getPath() {
        throw new UnsupportedOperationException("Cannot get path for VirtualFile: " + this);
    }

    @Override
    public VirtualFile findChild(String name) {
        VirtualFile[] children = listChildren();
        if (children != null) {
            for (VirtualFile child : children) {
                if (isNameEquals(child.getName())) {
                    return child;
                }
            }
        }
        return null;
    }

    @Override
    public void delete() throws IOException {
        getFileSystem().deleteFile(this);
    }

    @Override
    public void rename(String newName) throws IOException {
        getFileSystem().renameFile(this, newName);
    }

    @Override
    public byte[] asBytes() {
        try {
            return StreamUtils.readStreamBytes(openInputStream());
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public String asString() {
        try {
            return StreamUtils.readStream(openInputStream());
        } catch (IOException e) {
            return null;
        }
    }

    protected boolean isNameEquals(String name) {
        if (getFileSystem().isCaseSensitive()) {
            return StringUtils.isEqual(getName(), name);
        } else {
            return StringUtils.isEqualIgnoreCase(getName(), name);
        }
    }
}
