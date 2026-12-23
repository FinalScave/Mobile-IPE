package com.rapid.api.lang.util;

import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextChange;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * 文本操作工具
 * @author Scave
 */
public final class TextPatcher {
    /**
     * 根据文本改变参数修补文本
     * @param sourceText 源文本
     * @param change 修改参数
     * @return 返回修改后的文本
     */
    public static String patch(String sourceText, TextChange change) {
        try {
            Range range = change.range;
            BufferedReader reader = new BufferedReader(new StringReader(sourceText));
            StringWriter writer = new StringWriter();
            // 跳过没有改变文本的行
            int line = 0;
            while (line < range.start.line) {
                writer.write(reader.readLine() + '\n');
                line++;
            }
            // 跳过开始改变文本行中未改变的列
            for (int character = 0; character < range.start.character; character++) {
                writer.write(reader.read());
            }
            // 写入改变的文本
            writer.write(change.text);
            // 跳过文本改变的范围
            reader.skip(change.rangeLength);
            // 写入剩下的文本
            while (true) {
                int next = reader.read();

                if (next == -1) return writer.toString();
                else writer.write(next);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
