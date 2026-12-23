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

package com.rapid.api.lang.engine.highlight;

import java.util.HashMap;
import java.util.Map;

/**
 * 语言词语集
 * @author Scave
 */
public abstract class LanguageWords {

    private final Map<String, Integer> keywordsMap = new HashMap<>();
    private final Map<String, Integer> operatorMap = new HashMap<>();

    public boolean hasKeyword(String keyword) {
        return keywordsMap.containsKey(keyword);
    }

    public boolean hasKeyword(int token) {
        return keywordsMap.containsValue(token);
    }

    public int getKeywordToken(String keyword) {
        return keywordsMap.get(keyword);
    }

    public boolean hasOperator(String operator) {
        return operatorMap.containsKey(operator);
    }

    public boolean hasOperator(int token) {
        return operatorMap.containsValue(token);
    }

    public int getOperatorToken(String operator) {
        return operatorMap.get(operator);
    }

    public Map<String, Integer> getKeywordsMap() {
        return keywordsMap;
    }

    public Map<String, Integer> getOperatorMap() {
        return operatorMap;
    }

    /**
     * 添加关键字
     * @param keyword 关键字
     * @param token 标识
     */
    public void putKeyword(String keyword, int token) {
        keywordsMap.put(keyword, token);
    }

    /**
     * 添加符号
     * @param operator 符号
     * @param token 标识
     */
    public void putOperator(String operator, int token) {
        operatorMap.put(operator, token);
    }

    /**
     * 获取单行注释开始符号
     * @return 字符数组
     */
    public abstract char[] getLineCommentStart();

    /**
     * 获取多行注释开始符号
     * @return 字符数组
     */
    public abstract char[] getLongCommentStart();

    /**
     * 获取多行注释结束符号
     * @return 字符数组
     */
    public abstract char[] getLongCommentEnd();
}
