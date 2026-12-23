package studio.ai.base.api.page;

import java.util.List;

public interface AIPageController {
    List<ChatMessage> getMessages();

    void addMessage(ChatMessage message);

    void notifyMessagesChanged();

    void notifyMessagesChanged(int index);

    /**
     * 通知单条消息被插入。
     * 使用 notifyItemInserted 而非 notifyDataSetChanged，
     * 避免与后续增量更新（如 beginStreamResponse）产生布局状态冲突。
     *
     * @param index 插入位置
     */
    void notifyMessageInserted(int index);

    /**
     * 移除指定位置的消息。
     *
     * @param index 要移除的消息位置
     */
    void removeMessage(int index);

    /**
     * 通知单条消息被移除。
     *
     * @param index 被移除的消息位置
     */
    void notifyMessageRemoved(int index);

    /**
     * 准备接收流式消息。
     * 通常在这个方法里添加一个内容为空或显示"Thinking..."的 AssistantMessage 到列表末尾。
     */
    void beginStreamResponse();

    /**
     * 追加内容到最后一条消息（假设最后一条是正在生成的 AssistantMessage）。
     * 实现类需要确保在 UI 线程执行更新。
     *
     * @param token 新生成的文本片段
     */
    void appendStreamContent(String token);

    /**
     * 追加推理思考内容到最后一条消息。
     * @param token 推理思考文本片段
     */
    void appendThinkingContent(String token);

    /**
     * 标记流式传输结束。
     * 用于移除加载状态或进行 Markdown 最终渲染。
     */
    void endStreamResponse();

    /**
     * 设置输入框是否可用。
     * @param enabled true 启用，false 禁用
     */
    void setInputEnabled(boolean enabled);

    /**
     * 将操作投递到消息列表所在的 UI 线程执行，确保与 RecyclerView 布局同步。
     * 后台线程操作消息列表时必须通过此方法。
     */
    void post(Runnable action);
}
