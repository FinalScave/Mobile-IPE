package com.rapid.framework.program.lua.model;

import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.model.ProgramModel;

import org.json.JSONObject;

public class LuaScriptModel extends ProgramModel {
    public final static String MAIN = "main";
    public final static String DEFAULT_MAIN_FILE = "main.lua";

    /**
     * 入口文件名
     */
    public String main;

    public LuaScriptModel() {
        super(ProgramEngine.LUA);
    }

    @Override
    public void readJSON(JSONObject root) throws Exception {
        super.readJSON(root);
        this.main = root.optString(MAIN, DEFAULT_MAIN_FILE);
    }
}
