package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.logging.link.FileDiagnosticLink;
import com.rapid.api.framework.common.interaction.HyperLinkInterceptor;
import com.rapid.api.framework.common.interaction.HyperLinkOpeningOption;
import com.rapid.framework.data.link.HyperLink;

public class FileDiagnosticLinkInterceptor implements HyperLinkInterceptor {
    @Override
    public HyperLinkOpeningOption[] intercept(HyperLink link) {
        if (!(link instanceof FileDiagnosticLink)) {
            return null;
        }
        return new HyperLinkOpeningOption[]{new FileDiagnosticLinkHandler()};
    }
}
