package com.rapid.api.lang.engine.element;

/**
 * Type
 */
public interface TypeElement extends Element {
    /**
     * 获取全名称（可为空）
     * @return 全名称
     */
    String getQualifiedName();

    int getTypeKind();

    interface TypeKind {
        int INT = 0;
        int BYTE = 1;
        int CHAR = 2;
        int SHORT = 3;
        int LONG = 4;
        int FLOAT = 5;
        int DOUBLE = 6;
        int BOOLEAN = 7;
        int VOID = 8;
        int CLASS = 9;
        int ARRAY = 10;
    }
}
