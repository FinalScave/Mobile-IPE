package com.rapid.util.function;

@FunctionalInterface
public interface Predicate2<T1, T2> {

    /**
     * Evaluates this predicate on the given argument.
     *
     * @param arg1 the input argument1
     * @param arg2 the input argument2
     * @return {@code true} if the input argument matches the predicate,
     * otherwise {@code false}
     */
    boolean test(T1 arg1, T2 arg2);
}
