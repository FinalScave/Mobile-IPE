package com.rapid.framework.program;

public enum ProgramEngine {
    PLUGIN("plugin"),
    LUA("lua"),
    JS("js"),
    RPC("rpc"),
    CONFIG("config");

    public final String name;

    ProgramEngine(String name) {
        this.name = name;
    }

    public static ProgramEngine from(String name) {
        try {
            return ProgramEngine.valueOf(name.toUpperCase());
        } catch (Exception e) {
            return ProgramEngine.PLUGIN;
        }
    }
}
