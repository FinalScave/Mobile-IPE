package com.rapid.api.ext.project;

import android.graphics.drawable.Drawable;

import androidx.documentfile.provider.DocumentFile;

import com.rapid.api.ext.vfs.DocumentFileVirtualFile;
import com.rapid.api.project.structure.BasePSExpandableObject;
import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSObjectFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 工程结构文件
 * @author Scave
 */
public class PSDocumentFile extends BasePSExpandableObject
        implements PSCheckedNewChildObject {

    private final DocumentFile documentFile;

    public PSDocumentFile(DocumentFile file) {
        super(new DocumentFileVirtualFile(file));
        this.documentFile = file;
    }

    @Override
    public boolean isDirectory() {
        return documentFile.isDirectory();
    }

    @Override
    public String getName() {
        return documentFile.getName();
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public List<? extends PSObject> listChildren(List<PSObjectFilter> filters) {
        if (documentFile.isDirectory()) {
            DocumentFile[] files = documentFile.listFiles();
            List<PSDocumentFile> psFiles = new ArrayList<>();
            for (DocumentFile file : files) {
                PSDocumentFile psFile = new PSDocumentFile(file);
                if (canAccept(psFile, filters)) {
                    psFiles.add(psFile);
                }
            }
            return psFiles;
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PSDocumentFile)) return false;
        if (!super.equals(o)) return false;
        PSDocumentFile psFile = (PSDocumentFile) o;
        return Objects.equals(documentFile, psFile.documentFile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), documentFile);
    }

    @Override
    public int compareTo(PSObject o) {
        if (o instanceof PSDocumentFile) {
            return compare(documentFile, ((PSDocumentFile) o).documentFile);
        } else {
            return -1;
        }
    }

    private static int compare(DocumentFile o1, DocumentFile o2) {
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
}
