package com.rapid.api.lang.engine.lint;

/**
 * The class define severities of diagnostics
 * @author Scave
 */
public class DiagnosticSeverity {
    /**
     * The severity has reached the error level
     */
    public static final int ERROR = 5;
    /**
     * The severity has reached the warning level
     */
    public static final int WARNING = 4;
    /**
     * The severity has reached the info level
     */
    public static final int INFO = 3;
    /**
     * The severity has reached the hint level
     */
    public static final int HINT = 2;
    /**
     * 拼写错误
     */
    public static final int TYPO = 1;
}
