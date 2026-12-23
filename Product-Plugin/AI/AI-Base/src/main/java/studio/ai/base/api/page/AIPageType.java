package studio.ai.base.api.page;

public enum AIPageType {
    CHAT("chat", "AI聊天"),
    AGENT("agent", "AI Agent");

    public final String id;
    public final String displayName;

    AIPageType(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }
}
