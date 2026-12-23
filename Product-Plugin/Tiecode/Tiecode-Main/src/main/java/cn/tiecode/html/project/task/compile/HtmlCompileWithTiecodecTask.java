package cn.tiecode.html.project.task.compile;

import com.rapid.api.framework.project.toolchain.ToolchainService;

import cn.tiecode.compiler.TCContext;
import cn.tiecode.compiler.component.TCOptions;
import cn.tiecode.compiler.component.TCTargetPlatform;
import cn.tiecode.foundation.task.CompileWithTiecodecTask;
import cn.tiecode.html.project.TiecodeHtmlProject;

public class HtmlCompileWithTiecodecTask extends CompileWithTiecodecTask<TiecodeHtmlProject> {
    public HtmlCompileWithTiecodecTask(ToolchainService tools) {
        super(tools);
    }

    @Override
    protected void buildOptions(TCOptions options) {
        options.platform = TCTargetPlatform.HTML;
    }

    @Override
    protected void onCompileFinish(TCContext context) {

    }
}
