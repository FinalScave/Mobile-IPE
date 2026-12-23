package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.framework.common.interaction.HyperLinkInterceptor;
import com.rapid.api.framework.common.interaction.HyperLinkOpeningOption;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.framework.data.link.HyperLink;
import com.rapid.framework.data.registry.DefaultListRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HyperLinkServiceImpl extends DefaultListRegistry<HyperLinkInterceptor>
        implements HyperLinkService {

    public HyperLinkServiceImpl() {
        add(new FileDiagnosticLinkInterceptor());
    }

    @Override
    public List<HyperLinkOpeningOption> getOpeningOptions(HyperLink link) {
        List<HyperLinkOpeningOption> result = new ArrayList<>();
        final List<HyperLinkInterceptor> finalInterceptors = new ArrayList<>(list);
        for (HyperLinkInterceptor interceptor : finalInterceptors) {
            HyperLinkOpeningOption[] options = interceptor.intercept(link);
            if (options == null) {
                continue;
            }
            Collections.addAll(result, options);
        }
        return result;
    }

}
