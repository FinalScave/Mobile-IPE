package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 工程结构文件
 * @author Scave
 */
public class PSFile extends BasePSExpandableObject
        implements PSCheckedNewChildObject, PSCheckedRenameObject, PSCheckedDeleteObject {

    private File file;

    public PSFile(File file) {
        super(new LocalVirtualFile(file));
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    public boolean isFile() {
        return file.isFile();
    }

    @Override
    public boolean isDirectory() {
        return file.isDirectory();
    }

    @Override
    public String getName() {
        return file.getName();
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public List<? extends PSObject> listChildren(List<PSObjectFilter> filters) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                List<PSFile> psFiles = new ArrayList<>();
                for (File file : files) {
                    PSFile psFile = new PSFile(file);
                    if (canAccept(psFile, filters)) {
                        psFiles.add(psFile);
                    }
                }
                return psFiles;
            }
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PSFile)) return false;
        if (!super.equals(o)) return false;
        PSFile psFile = (PSFile) o;
        return Objects.equals(file, psFile.file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), file);
    }

    @Override
    public int compareTo(PSObject o) {
        if (o instanceof PSFile) {
            return compare(file, ((PSFile) o).file);
        } else {
            return -1;
        }
    }

    private static int compare(File o1, File o2) {
        if (o1.isDirectory() && o2.isFile()) {
            return -1;
        } else if (o1.isFile() && o2.isDirectory()) {
            return 1;
        } else {
            return o1.getName().compareTo(o2.getName());
        }
    }

    @Override
    public boolean addChild(PSObject child) {
        return true;
    }

    @Override
    public boolean delete() {
        FileUtils.delete(file);
        return true;
    }

    @Override
    public void rename(String newName) throws Exception {
        File newFile = new File(file.getParentFile(), newName);
        boolean result = file.renameTo(newFile);
        if (result) {
            this.file = newFile;
            this.virtualFile = new LocalVirtualFile(newFile);
        } else {
            throw new IllegalStateException("Cannot rename file: " + file);
        }
    }
}
