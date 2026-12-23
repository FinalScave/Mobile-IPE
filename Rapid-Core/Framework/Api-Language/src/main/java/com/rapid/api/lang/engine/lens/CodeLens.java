package com.rapid.api.lang.engine.lens;

import com.rapid.framework.data.document.Range;

/**
 * The class for storing information about code
 * @author Scave
 */
public class CodeLens {
    /**
     * The range of code
     */
    public Range range;
    /**
     * 命令
     */
    public Runnable work;

    public CodeLens() {}

    public CodeLens(Range range, Runnable work) {
        this.range = range;
        this.work = work;
    }
}
