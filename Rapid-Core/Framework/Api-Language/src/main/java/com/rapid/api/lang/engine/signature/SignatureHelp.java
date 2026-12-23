package com.rapid.api.lang.engine.signature;

import java.util.List;

/**
 * The class for storing signature helps
 * @author Scave
 */
public class SignatureHelp {

    /**
     * The signature information
     */
    public List<SignatureInfo> signatures;
    /**
     * The index of active signature
     */
    public int activeSignature;
    /**
     * The index of active parameter
     */
    public int activeParameter;

    public SignatureHelp() {
    }

    public SignatureHelp(List<SignatureInfo> signatures, Integer activeSignature, Integer activeParameter) {
        this.signatures = signatures;
        this.activeSignature = activeSignature;
        this.activeParameter = activeParameter;
    }
}
