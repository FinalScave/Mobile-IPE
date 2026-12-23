package com.rapid.framework.vfs;

import java.io.IOException;

public class VirtualFileException extends IOException {
    public VirtualFileException() {
    }

    public VirtualFileException(String message) {
        super(message);
    }

    public VirtualFileException(String message, Throwable cause) {
        super(message, cause);
    }

    public VirtualFileException(Throwable cause) {
        super(cause);
    }
}
