package studio.ai.base.api;


import com.rapid.framework.data.Key;

import studio.ai.base.api.agent.AgentService;

public class AIBaseKeys {
    public static final Key<LLMService> LLM_SERVICE = new Key<>(LLMService.class);
    public static final Key<AIPageService> AI_PAGE_SERVICE = new Key<>(AIPageService.class);
    public static final Key<AgentService> AGENT_SERVICE = new Key<>(AgentService.class);
}
