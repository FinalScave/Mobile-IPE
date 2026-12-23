package com.rapid.framework.program.wrapper;

import com.rapid.framework.annotation.Internal;
import com.rapid.framework.program.Program;
import com.rapid.framework.program.ProgramDescriptor;
import com.rapid.framework.program.model.ProgramModel;

import org.json.JSONException;

import java.io.IOException;

/**
 * 微程序包装器接口
 */
public interface ProgramWrapper<M extends ProgramModel, D extends ProgramDescriptor, P extends Program<D>> {
    /**
     * 获取微程序信息模型
     */
    M getModel();

    /**
     * 获取微程序类对象
     */
    P getProgram();

    /**
     * 获取微程序描述信息
     */
    D getDescriptor();

    @Internal
    boolean isBuiltin();

    @Internal
    boolean isActivated();

    @Internal
    boolean isEnabled();
}
