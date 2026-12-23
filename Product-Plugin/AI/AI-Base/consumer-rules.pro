# ============================================================
# AI-Base 模块 R8/ProGuard 消费者规则
# 此文件会被依赖 AI-Base 的所有模块（含主应用）自动消费
# ============================================================

-keepattributes *Annotation*, InnerClasses, MethodParameters

# ------ api 包：保留类名和 public 方法名，内部实现可混淆 ------

-keep class studio.ai.base.api.** {
    public <methods>;
    public <fields>;
}

# 保护所有 AgentTool 实现类的类名、public 方法名（跨模块反射访问）
-keep class * implements studio.ai.base.api.agent.AgentTool {
    <init>(...);
    public <methods>;
}

# ------ Kotlin Serialization 保护 ------

-keepclassmembers @kotlinx.serialization.Serializable class studio.ai.base.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

-if @kotlinx.serialization.Serializable class studio.ai.base.**
-keep,includedescriptorclasses class <1>$$serializer { *; }

# ------ 反射依赖保护 ------

# @Tool / @P 注解定义
-keep class studio.ai.base.client.tool.Tool { *; }
-keep class studio.ai.base.client.tool.P { *; }

# ToolParser 通过反射扫描和调用工具方法
-keep class studio.ai.base.client.tool.ToolParser { *; }
-keep class studio.ai.base.client.tool.ParsedTools { *; }
-keep class studio.ai.base.client.tool.ToolExecutorEntry { *; }
