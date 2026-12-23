package com.rapid.toolchain.java;

import org.eclipse.jdt.core.formatter.CodeFormatter;
import org.eclipse.jdt.internal.formatter.DefaultCodeFormatter;
import org.eclipse.jdt.internal.formatter.DefaultCodeFormatterOptions;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.Document;
import org.eclipse.text.edits.TextEdit;

public class JavaCodeFormatter {

    private final DefaultCodeFormatter formatter;

    public JavaCodeFormatter() {
        DefaultCodeFormatterOptions options = DefaultCodeFormatterOptions.getJavaConventionsSettings();
        options.tab_char = DefaultCodeFormatterOptions.SPACE;
        options.indentation_size = 4;
        options.insert_space_after_comma_in_method_invocation_arguments = true;
        options.comment_preserve_white_space_between_code_and_line_comments = true;
        formatter = new DefaultCodeFormatter(options);
    }

    private TextEdit format(String code) {
        return formatter.format(CodeFormatter.K_COMPILATION_UNIT, code,
                0, code.length(),
                0, System.lineSeparator());
    }

    public String formatText(String code) {
        Document document = new Document(code);
        try {
            format(code).apply(document);
            return document.get();
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
        return code;
    }
}
