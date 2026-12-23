package studio.java.android.page.structure.data;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

import studio.java.api.project.JavaProject;

public class ProjectVirtualFile extends AbstractVirtualFile {
    private JavaProject project;

    public ProjectVirtualFile(JavaProject project) {
        this.project = project;
    }

    @Override
    public String getName() {
        return project.getName();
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
        return URI.create("project://" + project.getName());
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return null;
    }
}
