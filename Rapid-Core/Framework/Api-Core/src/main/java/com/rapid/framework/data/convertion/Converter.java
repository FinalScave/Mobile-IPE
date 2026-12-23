package com.rapid.framework.data.convertion;

/**
 * 数据转换器
 * @param <S> 源数据类型
 * @param <T> 目标数据类型
 */
public interface Converter<S, T> {
    T convert(S source);
}
