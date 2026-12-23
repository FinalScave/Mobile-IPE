package com.rapid.framework.program.js;

import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.model.ProgramModel;

import org.json.JSONObject;

import java.io.File;

/**
 * Created by Scave on 2024/10/23
 */
public class JSModel extends ProgramModel {
    public final static String MAIN = "main";
    public final static String DEFAULT_MAIN_FILE = "main.js";

    /**
     * 入口文件名
     */
    public String main;

    public JSModel() {
        super(ProgramEngine.JS);
    }

    public JSModel(File programDir) {
        super(ProgramEngine.JS, programDir);
    }

    @Override
    public void readJSON(JSONObject root) throws Exception {
        super.readJSON(root);
        this.main = root.optString(MAIN, DEFAULT_MAIN_FILE);
    }
}
