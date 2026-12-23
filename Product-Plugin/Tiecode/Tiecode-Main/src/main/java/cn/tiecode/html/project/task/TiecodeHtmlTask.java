package cn.tiecode.html.project.task;

import com.rapid.api.framework.project.toolchain.ToolchainService;

import cn.tiecode.foundation.task.TiecodeTask;
import cn.tiecode.html.project.TiecodeHtmlProject;

public abstract class TiecodeHtmlTask extends TiecodeTask<TiecodeHtmlProject> {
    public TiecodeHtmlTask(ToolchainService tools) {
        super(tools);
    }
}
