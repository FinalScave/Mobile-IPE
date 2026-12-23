package com.rapid.api.logging;

import com.rapid.api.logging.link.FileDiagnosticLink;
import com.rapid.framework.data.link.HyperLink;

import java.io.File;

/**
 * File类型的日志/诊断信息实现
 * @author Scave
 */
public class FileDiagnostic extends AbstractDiagnostic<File> {

    public FileDiagnostic() {
    }

    public FileDiagnostic(String message) {
        super(message);
    }

    public FileDiagnostic(FileDiagnostic obj) {
        super(obj);
    }

    @Override
    public HyperLink asHyperLink() {
        return new FileDiagnosticLink(source, lineNumber, columnNumber);
    }

}
