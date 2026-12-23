package com.rapid.api.component.net;

public class ByteArrayResponse implements Response {
    private int code;
    private byte[] bytes;

    public ByteArrayResponse(int code, byte[] bytes) {
        this.code = code;
        this.bytes = bytes;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public byte[] getBytes() {
        return bytes;
    }

    @Override
    public String asString() {
        return new String(bytes);
    }
}
