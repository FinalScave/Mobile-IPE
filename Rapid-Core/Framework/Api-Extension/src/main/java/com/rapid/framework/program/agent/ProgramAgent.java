package com.rapid.framework.program.agent;

import com.rapid.framework.program.Program;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.model.ProgramModel;
import com.rapid.framework.program.wrapper.ProgramWrapper;

/**
 * 微程序激活器接口
 * @param <P> 微程序类型
 */
public interface ProgramAgent<
        M extends ProgramModel,
        P extends Program<?>,
        W extends ProgramWrapper<M, ?, P>> {

    /**
     * 创建微组件模型
     */
    M createModel();

    /**
     * 包装微组件的操作接口对象
     * @param manager 微组件管理对象
     * @param model 微组件模型
     */
    W wrapProgram(ProgramManager manager, M model);

    /**
     * 真正的加载微组件
     *
     * @param manager 微组件管理对象
     * @param wrapper 微组件包装对象
     */
    void load(ProgramManager manager, W wrapper) throws Exception;

    void activate(W wrapper) throws Exception;

    boolean deactivate(W wrapper);

    void doInstall(W wrapper);

    void doUninstall(W wrapper);
}
