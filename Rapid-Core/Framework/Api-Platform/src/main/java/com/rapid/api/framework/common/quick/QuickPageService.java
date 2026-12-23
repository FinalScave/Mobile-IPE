package com.rapid.api.framework.common.quick;

import com.rapid.api.component.QuickOperator;
import com.rapid.internal.assembly.common.QuickPageServiceAssembler;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

@AssembleBy(QuickPageServiceAssembler.class)
public interface QuickPageService extends Service, QuickOperator {
}
