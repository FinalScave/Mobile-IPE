package studio.ai.base.api.agent;

/**
 * Agent 工具标记接口。
 * 实现类需包含 {@code studio.ai.base.client.tool.Tool} 注解方法。
 */
public interface AgentTool {
    String getToolId();
    String getDisplayName();
}
