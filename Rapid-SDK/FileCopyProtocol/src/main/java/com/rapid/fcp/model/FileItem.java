package com.rapid.fcp.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class FileItem implements Parcelable {
    public final String absolutePath;
    public final String relativePath;

    public FileItem(String absolutePath, String relativePath) {
        this.absolutePath = absolutePath;
        this.relativePath = relativePath;
    }

    protected FileItem(Parcel in) {
        absolutePath = in.readString();
        relativePath = in.readString();
    }

    public static final Creator<FileItem> CREATOR = new Creator<FileItem>() {
        @Override
        public FileItem createFromParcel(Parcel in) {
            return new FileItem(in);
        }

        @Override
        public FileItem[] newArray(int size) {
            return new FileItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(absolutePath);
        dest.writeString(relativePath);
    }

    @Override
    public String toString() {
        return "FileItem{" +
                "absolutePath='" + absolutePath + '\'' +
                ", relativePath='" + relativePath + '\'' +
                '}';
    }
}
