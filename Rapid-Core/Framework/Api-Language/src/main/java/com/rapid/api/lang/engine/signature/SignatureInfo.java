package com.rapid.api.lang.engine.signature;

import java.util.List;

/**
 * The class for storing information about signature of method, variable, class and so on...
 * In fact, many symbols have signature information.
 * In Java, for example, the package, class, method, field...
 * In C++, for example, the namespace, class, function, variable...
 * ...
 * @author Scave
 */
public class SignatureInfo {

    /**
     * The label of signature
     */
    public String label;
    /**
     * The parameter information of signature
     */
    public List<ParameterInfo> parameters;

    public SignatureInfo() {
    }

    public SignatureInfo(String label, List<ParameterInfo> parameters) {
        this.label = label;
        this.parameters = parameters;
    }
}
