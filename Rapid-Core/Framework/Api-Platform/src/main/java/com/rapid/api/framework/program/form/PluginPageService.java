package com.rapid.api.framework.program.form;

import com.rapid.api.component.page.plugin.PluginPageOperator;
import com.rapid.internal.assembly.program.PluginFormServiceAssembler;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

/**
 * 插件窗口提供器
 * @author Scave
 */
@AssembleBy(PluginFormServiceAssembler.class)
public interface PluginPageService extends Service, PluginPageOperator {
}
