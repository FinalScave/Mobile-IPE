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

public final class TokenModel {
    public int token;
    public int line;
    public int column;
    public int index;
    public String text;
    public TokenModel prev;
    public TokenModel next;

    public TokenModel() {
    }

    public TokenModel(int token, int line, int column, String text) {
        this.token = token;
        this.line = line;
        this.column = column;
        this.text = text;
    }

    public TokenModel(int token, int line, int column, int index, String text) {
        this.token = token;
        this.line = line;
        this.column = column;
        this.index = index;
        this.text = text;
    }

    @Override
    public String toString() {
        return "TokenModel{" +
                "token=" + token +
                ", line=" + line +
                ", column=" + column +
                ", index=" + index +
                ", text='" + text + '\'' +
                ", prev=" + prev +
                ", next=" + next +
                '}';
    }
}