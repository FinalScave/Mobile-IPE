/*
 * Copyright (C) 2024 Qiplat Team All rights reserved.
 *
 *     This program is partially open-source software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.rapid.api.lang.engine.highlight.token;

/**
 * Token基础接口
 * @author Scave
 */
public interface Token {
    /**
     * 结束
     */
    int EOF = -1;

    /**
     * 换行
     */
    int NEWLINE = 200;
    /**
     * 空格
     */
    int WHITESPACE = 201;
    /**
     * 标识符
     */
    int IDENTIFIER = 202;
    /**
     * 注释
     */
    int COMMENT = 203;
    /**
     * 整数
     */
    int INTEGER_LITERAL = 204;
    /**
     * 浮点数
     */
    int FLOATING_POINT_LITERAL = 205;
    /**
     * 字符
     */
    int CHARACTER_LITERAL = 206;
    /**
     * 字符串
     */
    int STRING = 207;
    /**
     * 未知
     */
    int UNKNOWN = 208;
}
