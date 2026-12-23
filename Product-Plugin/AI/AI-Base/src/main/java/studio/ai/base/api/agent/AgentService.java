package studio.ai.base.api.agent;

import com.rapid.framework.service.Service;

import java.util.List;

import androidx.annotation.Nullable;
import studio.ai.base.api.page.AIPageController;

/**
 * Agent 服务接口，管理工具注册和聊天执行。
 */
public interface AgentService extends Service {
    void registerTool(AgentTool tool);

    void unregisterTool(String toolId);

    List<AgentTool> getTools();

    /**
     * 发起聊天，完成后在主线程回调 onComplete。
     */
    void chat(String userMessage, AIPageController controller, @Nullable Runnable onComplete);

    /**
     * 发起聊天（无完成回调）。
     */
    default void chat(String userMessage, AIPageController controller) {
        chat(userMessage, controller, null);
    }

    void cancel();

    boolean isRunning();
}
