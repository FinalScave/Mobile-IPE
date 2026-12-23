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

import java.io.Reader;

public class CharSeqReader extends Reader {
    int offset = 0;
    CharSequence src;

    public CharSeqReader(CharSequence src) {
        this.src = src;
    }

    @Override
    public void close() {
        src = null;
        offset = 0;
    }

    @Override
    public int read(char[] chars, int i, int i1) {
        int len = Math.min(src.length() - offset, i1);
        for (int n = 0; n < len; n++) {
            try {
                char c = src.charAt(offset++);
                chars[i++] = c;
            } catch (Exception e) {
                e.printStackTrace();;
            }
        }
        if (len <= 0)
            return  -1;
        return len;
    }
}