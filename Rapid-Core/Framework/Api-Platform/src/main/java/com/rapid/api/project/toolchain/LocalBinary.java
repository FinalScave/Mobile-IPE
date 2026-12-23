package com.rapid.api.project.toolchain;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 存储在本地的二进制可执行文件实现类
 */
public class LocalBinary implements Binary {
    private final String binPath;
    private final ProcessBuilder mBuilder = new ProcessBuilder();

    public LocalBinary(String binPath) {
        this.binPath = binPath;
    }

    @Override
    public int execute(List<String> args, OnExecutionCallback callback) {
        List<String> commands = new ArrayList<>();
        commands.add(binPath);
        commands.addAll(args);
        mBuilder.command(commands);
        mBuilder.redirectErrorStream(true);
        try {
            Process process = mBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader reader2 = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String line;
            while ((line = reader.readLine()) != null || (line = reader2.readLine()) != null) {
                callback.onPrintLine(LogLevel.INFO, line);
            }
            int exitCode = process.waitFor();
            reader.close();
            reader2.close();
            if (exitCode != 0) {
                callback.onPrintLine(LogLevel.ERROR, "Process exited with code " + exitCode);
                return exitCode;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return -1;
        }
        return 0;
    }

    protected String getBinaryPath() {
        return binPath;
    }
}
