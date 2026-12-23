package com.rapid.toolchain.shell;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Shell命令执行器
 *
 * @author Scave
 */
public class ShellExecutor {

    private final ProcessBuilder mBuilder = new ProcessBuilder();

    /**
     * 设置命令
     *
     * @param commands 命令集合
     */
    public void setCommands(List<String> commands) {
        mBuilder.command(commands);
    }

    /**
     * 执行命令并返回是否执行成功
     */
    public boolean execute(OnExecuteListener listener) {
        mBuilder.redirectErrorStream(true);
        try {
            Process process = mBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader reader2 = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String line;
            while ((line = reader.readLine()) != null || (line = reader2.readLine()) != null) {
                listener.onExecute(line);
            }
            int exitCode = process.waitFor();
            reader.close();
            reader2.close();
            if (exitCode != 0) {
                listener.onExecute("Process exited with code " + exitCode);
                return false;
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            listener.onExecute("Program exec failed!");
            return false;
        }
        return true;
    }

    /**
     * 命令执行监听器
     */
    public interface OnExecuteListener {
        /**
         * 正在执行
         *
         * @param line 每行输出的信息
         */
        void onExecute(String line);
    }
}
