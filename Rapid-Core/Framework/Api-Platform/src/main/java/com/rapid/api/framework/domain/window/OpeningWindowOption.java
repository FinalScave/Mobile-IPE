package com.rapid.api.framework.domain.window;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.api.project.structure.PSObject;

public abstract class OpeningWindowOption implements PSObjectOpeningOption {
    @Override
    public String getId() {
        return getChannel();
    }

    @Override
    public void open(PSObject object) {
        Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
        windowContainer.openWindow(object.getVirtualFile(), getChannel());
    }

    public abstract String getChannel();
}
