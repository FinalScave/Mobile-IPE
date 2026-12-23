package studio.ai.base.api;

public enum LLMTaskType {

    CHAT("chat", "聊天", "用于与用户直接交流，推荐使用较大的模型，尤其是推理模型"),

    SUPER("super", "复杂推理", "用于复杂场景任务的执行，推荐推理模型"),

    DEFAULT("default", "默认", "用于进行Agent相关的功能业务，推荐非推理模型，需要较快响应");

    public final LLMTaskTypeDesc value;

    LLMTaskType(LLMTaskTypeDesc value) {
        this.value = value;
    }

    LLMTaskType(String id, String name, String description) {
        this.value = new LLMTaskTypeDesc(id, name, description);
    }
}
