package com.rapid.fcp;

import android.os.Bundle;
import android.util.ArraySet;

import com.rapid.fcp.key.Constants;
import com.rapid.fcp.model.FileItem;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class TransferContext {
    private static class Holder {
        final static TransferContext INSTANCE = new TransferContext();
    }

    public static TransferContext getInstance() {
        return Holder.INSTANCE;
    }

    private List<FileItem> files;
    private String senderPkg;

    protected Bundle getFiles() {
        if (files == null) {
            return null;
        }
        Bundle bundle = new Bundle();
        bundle.putParcelableArray(Constants.KEY_FILES, files.toArray(new FileItem[0]));
        return bundle;
    }

    protected void setSenderPkg(String pkg) {
        this.senderPkg = pkg;
    }

    protected String getSenderPkg() {
        return senderPkg;
    }

    protected boolean hasWillCopyFiles() {
        return senderPkg != null;
    }

    protected void setFiles(List<FileItem> files) {
        this.files = files;
    }
}
