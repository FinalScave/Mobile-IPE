package com.rapid.api.framework.project.file;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.api.project.structure.PSObject;

public final class DefaultOpeningOption implements PSObjectOpeningOption {
    public final static DefaultOpeningOption INSTANCE = new DefaultOpeningOption();

    private DefaultOpeningOption() {}

    @Override
    public String getId() {
        return "default";
    }

    @Override
    public String getName() {
        return "在编辑器中打开";
    }

    @Override
    public void open(PSObject object) {
        Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
        windowContainer.openWindow(object.getVirtualFile());
    }
}