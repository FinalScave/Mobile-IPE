package com.rapid.api.logging;

import com.rapid.api.logging.link.URIDiagnosticLink;
import com.rapid.framework.data.link.HyperLink;

import java.net.URI;

/**
 * URI类型的日志/诊断信息实现
 * @author Scave
 */
public class URIDiagnostic extends AbstractDiagnostic<URI> {

    public URIDiagnostic() {
    }

    public URIDiagnostic(String message) {
        super(message);
    }

    public URIDiagnostic(URIDiagnostic obj) {
        super(obj);
    }

    @Override
    public HyperLink asHyperLink() {
        return new URIDiagnosticLink(source, lineNumber, columnNumber);
    }
}
