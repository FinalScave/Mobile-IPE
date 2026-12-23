package studio.java.android.page.structure.data;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

import studio.java.api.project.dependency.Dependency;

public class DependencyVirtualFile extends AbstractVirtualFile {
    private Dependency dependency;

    public DependencyVirtualFile(Dependency dependency) {
        this.dependency = dependency;
    }

    @Override
    public String getName() {
        return dependency.toString();
    }

    @Override
    public boolean isFile() {
        return false;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }

    @Override
    public VirtualFile getParent() {
        return null;
    }

    @Override
    public VirtualFile[] listChildren() {
        return new VirtualFile[0];
    }

    @Override
    public VirtualFile findChild(String name) {
        return null;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return null;
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        return null;
    }

    @Override
    public void delete() throws IOException {

    }

    @Override
    public void rename(String newName) throws IOException {

    }

    @Override
    public URI asURI() {
        return URI.create("dependency://" + dependency.toString());
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return null;
    }
}
