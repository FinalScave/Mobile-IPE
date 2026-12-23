package studio.ai.base.api;

import com.rapid.framework.service.Service;

import studio.ai.base.client.ChatClient;

public interface LLMService extends Service {
    ChatClient getClient(LLMTaskType llmTaskType);

    void reloadConfig();

    boolean isAIConfigured();
}
