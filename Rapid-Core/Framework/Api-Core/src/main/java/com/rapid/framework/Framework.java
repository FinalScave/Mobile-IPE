package com.rapid.framework;

/**
 * 单元框架类
 */
public interface Framework extends Disposable {
    /**
     * 获取单元框架的标识符
     * @return 如果为Project单元，则返回项目管理器的typeId
     */
    String getIdentifier();
}
