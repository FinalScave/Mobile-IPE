package studio.java.android.event;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.receiver.LogReceiverEvent;
import com.rapid.api.logging.util.AndroidLogParser;
import com.rapid.framework.event.AbstractEvent;
import com.rapid.api.logging.LogMessage;
import com.rapid.api.logging.Logger;

public class DefaultLogReceiverEvent extends AbstractEvent implements LogReceiverEvent {

    @Override
    public void onReceiveLogLine(String logLine) {
        Logger logger = Platform.getLogger();
        try {
            LogMessage message = AndroidLogParser.parseLog(logLine);
            logger.log(message);
        } catch (Throwable ignore) {
            logger.info(logLine);
        }
    }

    @Override
    public void onReceiveStackTrace(Throwable throwable) {
        Logger logger = Platform.getLogger();
        logger.trace(throwable);
    }

    @Override
    public void onReceiveAppMemory(long heapMemory, long freeMemory, long rssMemory) {

    }
}
