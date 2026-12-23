package studio.ai.base;

import org.junit.Test;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import studio.ai.base.client.AiResult;
import studio.ai.base.client.ChatClient;
import studio.ai.base.client.StreamingChatHandler;
import studio.ai.base.client.model.RequestMessage;

import static org.junit.Assert.*;

/**
 * 测试 ChatClient 的 SSE 流处理。
 * 验证 onComplete / onError 的触发行为，以及 readUtf8Line 的 EOF 处理。
 */
public class OkHttpSseAdapterTest {

    /**
     * 模拟一个标准 OpenAI SSE 响应，验证 ChatClient 是否正确触发 onComplete。
     */
    @Test
    public void testSseStreamEndTriggersOnComplete() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();
        System.out.println("[TEST] Mock SSE server on port " + port);

        Thread serverThread = new Thread(() -> {
            try (Socket client = serverSocket.accept()) {
                byte[] buf = new byte[4096];
                client.getInputStream().read(buf);

                OutputStream out = client.getOutputStream();
                PrintWriter writer = new PrintWriter(out, false);

                writer.print("HTTP/1.1 200 OK\r\n");
                writer.print("Content-Type: text/event-stream\r\n");
                writer.print("Cache-Control: no-cache\r\n");
                writer.print("\r\n");
                writer.flush();

                // SSE 事件 1
                writer.print("data: {\"id\":\"1\",\"choices\":[{\"delta\":{\"content\":\"Hello\"},\"index\":0}]}\n\n");
                writer.flush();
                Thread.sleep(100);

                // SSE 事件 2
                writer.print("data: {\"id\":\"2\",\"choices\":[{\"delta\":{\"content\":\" World\"},\"index\":0}]}\n\n");
                writer.flush();
                Thread.sleep(100);

                // SSE 结束标记
                writer.print("data: [DONE]\n\n");
                writer.flush();
                Thread.sleep(100);

                client.close();
                System.out.println("[TEST] Server closed connection");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        ChatClient chatClient = new ChatClient(
                "http://localhost:" + port + "/v1",
                "test-key", "test-model", 1.0, null, false, 5, 10
        );

        List<String> callbacks = Collections.synchronizedList(new ArrayList<>());
        List<String> contentParts = Collections.synchronizedList(new ArrayList<>());
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch doneLatch = new CountDownLatch(1);

        List<RequestMessage> messages = Collections.singletonList(
                new RequestMessage("user", "Hello", null, null, null)
        );

        chatClient.chatStream(messages, null, new StreamingChatHandler() {
            @Override
            public void onPartialThinking(String text) {
                callbacks.add("onPartialThinking");
            }

            @Override
            public void onPartialResponse(String text) {
                System.out.println("[CALLBACK] onPartialResponse: " + text);
                callbacks.add("onPartialResponse");
                contentParts.add(text);
            }

            @Override
            public void onComplete(AiResult response) {
                System.out.println("[CALLBACK] onComplete, text=" + response.getText());
                callbacks.add("onComplete");
                doneLatch.countDown();
            }

            @Override
            public void onError(Throwable error) {
                System.out.println("[CALLBACK] onError: " + error.getClass().getSimpleName() + " - " + error.getMessage());
                callbacks.add("onError");
                errors.add(error.getClass().getSimpleName() + ": " + error.getMessage());
                doneLatch.countDown();
            }
        });

        boolean completed = doneLatch.await(15, TimeUnit.SECONDS);
        serverSocket.close();

        System.out.println("\n===== TEST RESULTS =====");
        System.out.println("Completed within timeout: " + completed);
        System.out.println("Callback sequence: " + callbacks);
        System.out.println("Content parts: " + contentParts);
        System.out.println("Errors: " + errors);
        System.out.println("========================\n");

        assertTrue("Should complete within timeout", completed);
        assertTrue("Should receive partial responses", contentParts.size() >= 2);

        // 核心断言：onComplete 应该被调用，而不是 onError
        if (callbacks.contains("onError")) {
            fail("onError was called instead of onComplete. Error: " + errors);
        }

        assertTrue("onComplete should be called", callbacks.contains("onComplete"));
    }

    /**
     * 模拟真实场景：服务器发完 [DONE] 后不关闭连接（HTTP keep-alive）。
     * ChatClient 应在检测到 [DONE] 后立即退出，不阻塞。
     */
    @Test
    public void testSseStreamServerKeepAlive_completesImmediately() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();
        System.out.println("[TEST] Mock SSE server (keep-alive) on port " + port);

        Thread serverThread = new Thread(() -> {
            try (Socket client = serverSocket.accept()) {
                byte[] buf = new byte[4096];
                client.getInputStream().read(buf);

                OutputStream out = client.getOutputStream();
                PrintWriter writer = new PrintWriter(out, false);

                writer.print("HTTP/1.1 200 OK\r\n");
                writer.print("Content-Type: text/event-stream\r\n");
                writer.print("Connection: keep-alive\r\n");
                writer.print("\r\n");
                writer.flush();

                writer.print("data: {\"id\":\"1\",\"choices\":[{\"delta\":{\"content\":\"Hello\"},\"index\":0}]}\n\n");
                writer.flush();
                Thread.sleep(100);

                writer.print("data: [DONE]\n\n");
                writer.flush();

                // 模拟真实 LLM 提供商：发完 [DONE] 后不关闭连接
                System.out.println("[TEST] Server sent [DONE], NOT closing connection (simulating keep-alive)");
                Thread.sleep(15_000);
                client.close();
                System.out.println("[TEST] Server finally closed connection");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        ChatClient chatClient = new ChatClient(
                "http://localhost:" + port + "/v1",
                "test-key", "test-model", 1.0, null, false, 5, 10
        );

        List<String> callbacks = Collections.synchronizedList(new ArrayList<>());
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch doneLatch = new CountDownLatch(1);

        long startTime = System.currentTimeMillis();

        List<RequestMessage> messages = Collections.singletonList(
                new RequestMessage("user", "Hello", null, null, null)
        );

        chatClient.chatStream(messages, null, new StreamingChatHandler() {
            @Override
            public void onPartialThinking(String text) { }

            @Override
            public void onPartialResponse(String text) {
                callbacks.add("onPartialResponse");
            }

            @Override
            public void onComplete(AiResult response) {
                System.out.println("[CALLBACK] onComplete at " + (System.currentTimeMillis() - startTime) + "ms");
                callbacks.add("onComplete");
                doneLatch.countDown();
            }

            @Override
            public void onError(Throwable error) {
                System.out.println("[CALLBACK] onError at " + (System.currentTimeMillis() - startTime) + "ms: "
                        + error.getClass().getSimpleName() + " - " + error.getMessage());
                callbacks.add("onError");
                errors.add(error.getClass().getSimpleName() + ": " + error.getMessage());
                doneLatch.countDown();
            }
        });

        boolean completed = doneLatch.await(5, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - startTime;
        serverSocket.close();

        System.out.println("\n===== KEEP-ALIVE TEST RESULTS =====");
        System.out.println("Completed: " + completed + " (took " + elapsed + "ms)");
        System.out.println("Callbacks: " + callbacks);
        System.out.println("Errors: " + errors);
        System.out.println("====================================\n");

        assertTrue("Should complete within timeout", completed);

        // 核心验证：在 keep-alive 场景下，ChatClient 检测到 [DONE] 后应立即触发 onComplete
        assertTrue("onComplete should be called (not blocked by keep-alive)", callbacks.contains("onComplete"));
        assertFalse("onError should NOT be called", callbacks.contains("onError"));

        // 验证响应时间：应在几秒内完成，而非阻塞到读取超时（10秒）
        assertTrue("Should complete quickly (< 3s), actual: " + elapsed + "ms", elapsed < 3000);
    }

    /**
     * 对比测试：使用 readUtf8Line()（返回 null 而非抛异常）的行为。
     */
    @Test
    public void testReadUtf8LineVsStrict() throws Exception {
        String sseData = "data: hello\n\ndata: [DONE]\n\n";
        byte[] bytes = sseData.getBytes();

        // readUtf8Line (非严格模式) — 应该返回 null 而非抛异常
        okio.Buffer buffer = new okio.Buffer();
        buffer.write(bytes);

        List<String> lines = new ArrayList<>();
        String line;
        while ((line = buffer.readUtf8Line()) != null) {
            lines.add(line);
        }
        System.out.println("readUtf8Line results: " + lines);

        // readUtf8LineStrict (严格模式) — 在 EOF 时抛异常
        okio.Buffer buffer2 = new okio.Buffer();
        buffer2.write(bytes);

        List<String> strictLines = new ArrayList<>();
        boolean threwException = false;
        try {
            while (!buffer2.exhausted()) {
                strictLines.add(buffer2.readUtf8LineStrict());
            }
        } catch (java.io.EOFException e) {
            threwException = true;
            System.out.println("readUtf8LineStrict threw EOFException: " + e.getMessage());
        }
        System.out.println("readUtf8LineStrict results: " + strictLines);
        System.out.println("Threw EOFException: " + threwException);

        System.out.println("\n===== COMPARISON =====");
        System.out.println("readUtf8Line: safe, returns null on EOF");
        System.out.println("readUtf8LineStrict: throws EOFException on EOF without newline");
        System.out.println("======================");
    }
}
