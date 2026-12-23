package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.Platform;
import com.rapid.api.logging.link.FileDiagnosticLink;
import com.rapid.api.component.widget.window.Editable;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.framework.common.interaction.HyperLinkOpeningOption;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.framework.data.link.HyperLink;
import com.rapid.framework.vfs.local.LocalVirtualFile;

public class FileDiagnosticLinkHandler implements HyperLinkOpeningOption {
    @Override
    public String getName() {
        return "跳转";
    }

    @Override
    public void open(HyperLink target) {
        FileDiagnosticLink link = (FileDiagnosticLink) target;
        int line = link.line;
        int column = link.column;
        Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
        Window window = windowContainer.openWindow(new LocalVirtualFile(link.getFile()));
        if (window instanceof Editable) {
            line = line - 1;
            column = column - 1;
            if (line < 0) {
                line = 0;
            }
            if (column < 0) {
                column = 0;
            }
            ((Editable) window).gotoPosition(line, column);
        }
        DomainPageService domainPageProvider = Platform.getService(DomainServiceKeys.PAGE);
        if (domainPageProvider.isAnyAreaOpen()) {
            domainPageProvider.closeAreas();
        }
    }
}
