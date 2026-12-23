/*
 * Copyright (C) 2023~2024 Qiplat Team All rights reserved.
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

import com.rapid.framework.data.document.Range;

/**
 * The class for storing the highlight range and kind of the part of a text document
 * Attention!This class may not be in use
 * @author Scave
 */
// TODO: 2021/11/8
public class DocumentHighlight {
    /**
     * The range of the highlight
     */
    public Range range;

    /**
     * The color of the highlight
     */
    public int color;

    public boolean bold;

    public boolean italic;

    public boolean strikeThrough;
}
