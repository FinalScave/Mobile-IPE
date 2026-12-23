package studio.ai.base.api.page

enum class ChatMessageRole(value: String) {
    USER("user"),
    ASSISTANT("assistant"),
    SYSTEM("system"),
    TOOL("tool"),
}

sealed class ChatMessage(
    val role: ChatMessageRole,
    val content: String,
) {
    class UserMessage(content: String) : ChatMessage(ChatMessageRole.USER, content)
    class AssistantMessage(
        content: String,
        val thinkingContent: String = ""
    ) : ChatMessage(ChatMessageRole.ASSISTANT, content)
    class SystemMessage(content: String) : ChatMessage(ChatMessageRole.SYSTEM, content)

    class ToolMessage(
        content: String,
        val toolName: String = "",
        val toolCallId: String = "",
        val status: ToolStatus = ToolStatus.COMPLETED
    ) : ChatMessage(ChatMessageRole.TOOL, content)
}

enum class ToolStatus {
    INVOKING,
    COMPLETED,
    FAILED
}
