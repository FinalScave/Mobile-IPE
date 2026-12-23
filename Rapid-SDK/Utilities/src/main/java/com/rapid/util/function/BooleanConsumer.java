package com.rapid.util.function;

/**
 * Represents an operation that accepts a single input argument and returns no
 * result. Unlike most other functional interfaces, {@code BooleanConsumer} is expected
 * to operate via side-effects.
 */
@FunctionalInterface
public interface BooleanConsumer {

    /**
     * Performs this operation on the given bool argument.
     *
     * @param value the input argument
     */
    void accept(boolean value);
}
