package com.qiplat.develop.page.module.console.io;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.util.LinkedList;
import java.util.Queue;

/**
 * 控制台流管理器
 *
 * @author Scave
 */
public class ConsoleStreamManager {

    private final ConsoleInputStream inputStream;
    private final ConsoleOutputStream outputStream;
    private OutputListener outputListener;
    private boolean inputting;

    public ConsoleStreamManager() {
        this.inputStream = new ConsoleInputStream();
        this.outputStream = new ConsoleOutputStream();
    }

    public ConsoleInputStream getInputStream() {
        return inputStream;
    }

    public ConsoleOutputStream getOutputStream() {
        return outputStream;
    }

    public boolean isInputting() {
        return inputting;
    }

    public void setInputting(boolean inputting) {
        this.inputting = inputting;
    }

    public void closeStream() {
        try {
            inputStream.close();
            outputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public class ConsoleInputStream extends InputStream {

        private final Queue<Integer> byteList;
        private final CharBuffer charBuffer;
        private final ByteBuffer byteBuffer;
        private final CharsetEncoder encoder;

        private ConsoleInputStream() {
            this.byteList = new LinkedList<>();
            this.charBuffer = CharBuffer.allocate(1);
            this.byteBuffer = ByteBuffer.allocate(5);
            this.encoder = Charset.defaultCharset().newEncoder();
        }

        public void writeString(String sb) {
            try {
                synchronized (byteList) {
                    for (int i = 0; i < sb.length(); i++) {
                        charBuffer.rewind();
                        charBuffer.append(sb.charAt(i));
                        charBuffer.rewind();
                        byteBuffer.rewind();
                        encoder.encode(charBuffer, byteBuffer, false);
                        int position = byteBuffer.position();
                        byteBuffer.rewind();
                        for (int j = 0; j < position; j++) {
                            if (!inputting) {
                                outputStream.write(byteBuffer.get());
                            } else {
                                byteList.add((int) byteBuffer.get());
                            }
                        }
                    }
                    if (!inputting) {
                        outputStream.write(10);
                        outputStream.flush();
                    } else {
                        byteList.add(10);
                    }
                    byteList.notifyAll();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public int read() {
            int data = -1;
            try {
                synchronized (byteList) {
                    if (byteList.size() == 0) {
                        byteList.wait();
                    }
                    Integer i = byteList.poll();
                    if (i != null) {
                        data = i;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return data;
        }

        @Override
        public int read(byte[] bytes, int off, int len) {
            int pos = 0;
            try {
                synchronized (byteList) {
                    while (byteList.size() == 0) {
                        byteList.wait();
                    }
                    while (!byteList.isEmpty() && pos < len) {
                        Integer i = byteList.poll();
                        if (i != null) {
                            bytes[off + pos] = (byte) i.intValue();
                            pos++;
                        }
                    }
                }
                return pos;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return -1;
        }

    }

    class ConsoleOutputStream extends OutputStream {
        @Override
        public void write(final int n) {
        }

        @Override
        public void write(@NonNull byte[] array, final int n, final int n2) {
            String text = new String(array, n, n2);
            if (outputListener != null) {
                outputListener.output(text);
            }
        }
    }

    public void setOutputListener(OutputListener outputListener) {
        this.outputListener = outputListener;
    }

    public interface OutputListener {
        void output(String text);
    }
}
