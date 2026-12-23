package studio.ai.base;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import studio.ai.base.agent.AgentExecutor;
import studio.ai.base.api.agent.AgentTool;
import studio.ai.base.api.page.AIPageController;
import studio.ai.base.api.page.ChatMessage;
import studio.ai.base.client.AiResult;
import studio.ai.base.client.ChatClient;
import studio.ai.base.client.StreamingChatHandler;
import studio.ai.base.client.model.FunctionCall;
import studio.ai.base.client.model.RequestMessage;
import studio.ai.base.client.model.ToolCall;
import studio.ai.base.client.model.ToolDefinition;
import studio.ai.base.client.tool.Tool;

import static org.junit.Assert.*;

/**
 * 测试 AgentExecutor 的单模型流式循环架构。
 * <p>
 * 验证 doExecute 中流式请求 + finishReason 驱动的工具调用循环。
 */
public class AgentStreamToolCallTest {

    // ==================== Mock 组件 ====================

    /**
     * Mock ChatClient：按序列返回预设的 AiResult。
     * 同时支持 chat() 和 chatStream()，chatStream() 同步触发 onComplete。
     */
    static class MockClient extends ChatClient {
        private final Queue<AiResult> responses = new LinkedList<>();
        private final AtomicInteger streamCallCount = new AtomicInteger(0);

        MockClient() {
            super("http://mock", "mock-key", "mock-model", 1.0, null, false, 1, 1);
        }

        void enqueue(AiResult... items) {
            responses.addAll(Arrays.asList(items));
        }

        @Override
        public AiResult chat(List<RequestMessage> messages, List<ToolDefinition> tools) {
            AiResult next = responses.poll();
            if (next == null) {
                return new AiResult(null, null, Collections.emptyList(), "stop");
            }
            return next;
        }

        @Override
        public void chatStream(List<RequestMessage> messages, List<ToolDefinition> tools, StreamingChatHandler handler) {
            streamCallCount.incrementAndGet();
            AiResult next = responses.poll();
            if (next == null) {
                next = new AiResult(null, null, Collections.emptyList(), "stop");
            }

            // 模拟流式输出文本
            if (next.getText() != null && !next.getText().isEmpty()) {
                handler.onPartialResponse(next.getText());
            }

            handler.onComplete(next);
        }

        int getStreamCallCount() {
            return streamCallCount.get();
        }
    }

    /**
     * Mock AIPageController：post() 同步执行，messages 使用真实列表。
     */
    static class MockAIPageController implements AIPageController {
        private final List<ChatMessage> messages = new ArrayList<>();

        @Override
        public List<ChatMessage> getMessages() {
            return messages;
        }

        @Override
        public void addMessage(ChatMessage message) {
            messages.add(message);
        }

        @Override
        public void notifyMessagesChanged() { }

        @Override
        public void notifyMessagesChanged(int index) { }

        @Override
        public void notifyMessageInserted(int index) { }

        @Override
        public void removeMessage(int index) {
            if (index >= 0 && index < messages.size()) {
                messages.remove(index);
            }
        }

        @Override
        public void notifyMessageRemoved(int index) { }

        @Override
        public void beginStreamResponse() {
            messages.add(new ChatMessage.AssistantMessage("", ""));
        }

        @Override
        public void appendStreamContent(String token) { }

        @Override
        public void appendThinkingContent(String token) { }

        @Override
        public void endStreamResponse() { }

        @Override
        public void setInputEnabled(boolean enabled) { }

        @Override
        public void post(Runnable action) {
            // 同步执行，不走 UI 线程
            action.run();
        }
    }

    /**
     * Mock AgentTool：带 @Tool 注解的无参方法，记录调用次数。
     * 无参方法避免了对 Java -parameters 编译选项的依赖。
     */
    static class MockAgentToolImpl implements AgentTool {
        final AtomicInteger callCount = new AtomicInteger(0);
        private final String toolId;
        private final String displayName;

        MockAgentToolImpl(String toolId, String displayName) {
            this.toolId = toolId;
            this.displayName = displayName;
        }

        @Override
        public String getToolId() {
            return toolId;
        }

        @Override
        public String getDisplayName() {
            return displayName;
        }

        @Tool("读取文件内容")
        public String readFile() {
            callCount.incrementAndGet();
            return "文件内容: mock content";
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建一个包含工具调用的 AiResult（finishReason = "tool_calls"）。
     */
    private static AiResult toolCallResult(String toolName) {
        ToolCall toolCall = new ToolCall(
                "call_" + toolName + "_" + System.nanoTime(),
                "function",
                new FunctionCall(toolName, "{}"),
                null
        );
        return new AiResult(null, null, Collections.singletonList(toolCall), "tool_calls");
    }

    /**
     * 创建一个无工具调用的 AiResult（finishReason = "stop"）。
     */
    private static AiResult textResult(String text) {
        return new AiResult(text, null, Collections.emptyList(), "stop");
    }

    /**
     * 创建 AgentExecutor，使用单 client。
     */
    private static AgentExecutor createExecutor(
            ChatClient client,
            List<AgentTool> tools,
            AIPageController controller,
            boolean[] finished
    ) {
        return new AgentExecutor(
                client,
                tools,
                controller,
                "你是测试用的编程助手。",
                new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        finished[0] = true;
                        return Unit.INSTANCE;
                    }
                }
        );
    }

    // ==================== 测试用例 ====================

    /**
     * 核心测试：流式输出 → 工具调用 → 流式输出 → 再次工具调用 → 最终流式
     * <p>
     * 流程（单模型循环）：
     * 1. 第1轮流式：返回工具调用 → 执行 readFile
     * 2. 第2轮流式：返回工具调用 → 执行 readFile
     * 3. 第3轮流式：返回纯文本 → 结束
     */
    @Test
    public void testStreamingToolCallLoop() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        // 添加初始用户消息
        controller.getMessages().add(new ChatMessage.UserMessage("请帮我分析项目结构"));

        // === 设置响应序列 ===
        client.enqueue(
                toolCallResult("readFile"),     // 第1轮：工具调用
                toolCallResult("readFile"),     // 第2轮：工具调用
                textResult("项目结构分析完成")    // 第3轮：纯文本结束
        );

        // === 执行 ===
        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        // === 断言 ===
        assertTrue("onFinish 应被调用", finished[0]);
        assertEquals("工具应被调用 2 次", 2, tool.callCount.get());
        assertEquals("流式模型应被调用 3 次", 3, client.getStreamCallCount());
    }

    /**
     * 创建一个包含工具调用的 AiResult（finishReason = "tool_calls"），带自定义参数。
     */
    private static AiResult toolCallResultWithArgs(String toolName, String args) {
        ToolCall toolCall = new ToolCall(
                "call_" + toolName + "_" + System.nanoTime(),
                "function",
                new FunctionCall(toolName, args),
                null
        );
        return new AiResult(null, null, Collections.singletonList(toolCall), "tool_calls");
    }

    /**
     * 测试：当 MAX_TOOL_ROUNDS 耗尽时停止循环。
     * 每次工具调用参数不同，避免触发 doom loop 检测。
     */
    @Test
    public void testStopsWhenMaxRoundsReached() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        controller.getMessages().add(new ChatMessage.UserMessage("请帮我查看文件"));

        // 30 轮全部返回工具调用，每轮参数不同避免 doom loop
        for (int i = 0; i < 30; i++) {
            client.enqueue(toolCallResultWithArgs("readFile", "{\"index\":" + i + "}"));
        }

        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        assertTrue("onFinish 应被调用", finished[0]);
        assertEquals("工具应被调用 30 次", 30, tool.callCount.get());
        assertEquals("流式模型应被调用 30 次", 30, client.getStreamCallCount());
    }

    /**
     * 测试：无工具调用，一次流式即完成。
     */
    @Test
    public void testSimpleStreamWithoutToolCalls() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        controller.getMessages().add(new ChatMessage.UserMessage("你好"));

        client.enqueue(textResult("你好，有什么可以帮助你的？"));

        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        assertTrue("onFinish 应被调用", finished[0]);
        assertEquals("工具不应被调用", 0, tool.callCount.get());
        assertEquals("流式模型应被调用 1 次", 1, client.getStreamCallCount());
    }

    /**
     * 测试 doom loop 检测：连续3次相同工具调用应终止。
     */
    @Test
    public void testDoomLoopDetection() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        controller.getMessages().add(new ChatMessage.UserMessage("请读取文件"));

        // 连续返回完全相同的工具调用（应在第3次被检测为 doom loop）
        for (int i = 0; i < 5; i++) {
            client.enqueue(toolCallResult("readFile"));
        }
        client.enqueue(textResult("完成"));

        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        assertTrue("onFinish 应被调用", finished[0]);
        // doom loop 在第3次检测到，所以工具最多执行 3 次（第1次+第2次正常，第3次检测到 loop 后 break）
        assertTrue("工具调用次数应 <= 3（doom loop 检测）", tool.callCount.get() <= 3);
    }

    /**
     * 测试文本内工具调用提取：模型在文本中以 Markdown 代码块输出工具调用，
     * 标准 tool_calls 字段为空，应从文本中提取并执行。
     */
    @Test
    public void testTextBasedToolCallExtraction() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        controller.getMessages().add(new ChatMessage.UserMessage("请查看文件"));

        // 第1轮：标准 tool_calls 为空，但文本中包含 Markdown 代码块格式的工具调用
        String textWithToolCall = "让我帮你查看文件内容。\n\n```json\n{\"name\": \"readFile\", \"arguments\": {}}\n```";
        client.enqueue(textResult(textWithToolCall));
        // 第2轮：正常文本回复
        client.enqueue(textResult("文件内容分析完成。"));

        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        assertTrue("onFinish 应被调用", finished[0]);
        assertEquals("工具应被调用 1 次（从文本中提取）", 1, tool.callCount.get());
        assertEquals("流式模型应被调用 2 次", 2, client.getStreamCallCount());
    }

    /**
     * 测试豆包格式的文本工具调用提取：
     * <|FunctionCallBegin|>[{"name":"readFile","params":{}}]<|FunctionCallEnd|>
     */
    @Test
    public void testDoubaoFunctionCallTagExtraction() {
        MockClient client = new MockClient();
        MockAIPageController controller = new MockAIPageController();
        MockAgentToolImpl tool = new MockAgentToolImpl("readFile", "读取文件");

        controller.getMessages().add(new ChatMessage.UserMessage("请查看文件"));

        String textWithTag = "我需要查看文件内容。<|FunctionCallBegin|>[{\"name\": \"readFile\", \"params\": {}}]<|FunctionCallEnd|>";
        client.enqueue(textResult(textWithTag));
        client.enqueue(textResult("文件分析完成。"));

        final boolean[] finished = {false};
        AgentExecutor executor = createExecutor(client,
                Collections.singletonList((AgentTool) tool), controller, finished);
        executor.execute();

        assertTrue("onFinish 应被调用", finished[0]);
        assertEquals("工具应被调用 1 次（从豆包标记中提取）", 1, tool.callCount.get());
        assertEquals("流式模型应被调用 2 次", 2, client.getStreamCallCount());
    }
}
