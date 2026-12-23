package tdr.util;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * 日志阅读器
 *
 * @author Scave
 */
public class TDRLogcatReader {

    public static void onContext(Context appContext, String debuggerPkg) {
        TDRSender.onContext(appContext, debuggerPkg);
        MemoryAnalyzer.initialize();
        new LogcatReadThread().start();
    }

    static class LogcatReadThread extends Thread {
        @Override
        public void run() {
            try {
                BufferedReader bufferedReader = new BufferedReader(
                        new InputStreamReader(
                                Runtime.getRuntime().exec("logcat -v threadtime").getInputStream()
                        ), 20);
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line != null) {
                        TDRSender.sendLogLine(line);
                    } else {
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
