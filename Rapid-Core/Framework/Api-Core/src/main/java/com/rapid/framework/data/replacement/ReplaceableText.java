package com.rapid.framework.data.replacement;

import android.content.Context;

import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ReplaceableText implements Replaceable<String> {
    private List<ReplaceContent> replaceContents = new ArrayList<>();
    private String text;

    public ReplaceableText(String text) {
        this.text = text;
    }

    public static ReplaceableText fromStream(InputStream stream) throws IOException {
        String text = StreamUtils.readStream(stream);
        return new ReplaceableText(text);
    }

    public static ReplaceableText fromFile(File file) throws IOException {
        String text = FileUtils.readFile(file);
        return new ReplaceableText(text);
    }

    public static ReplaceableText fromAsset(Context context, String name) throws IOException {
        String text = AssetUtils.readAsset(context, name);
        return new ReplaceableText(text);
    }

    @Override
    public ReplaceableText addReplaceContent(String target, String replacement) {
        replaceContents.add(new TextReplaceContent(target, replacement));
        return this;
    }

    @Override
    public ReplaceableText addReplaceContent(ReplaceContent replaceContent) {
        replaceContents.add(replaceContent);
        return this;
    }

    public ReplaceableText append(String text) {
        this.text += text;
        return this;
    }

    public ReplaceableText appendLine(String text) {
        this.text += "\n" +  text;
        return this;
    }

    @Override
    public String replace() {
        for (ReplaceContent replaceContent : replaceContents) {
            text = text.replace(replaceContent.getTarget(), replaceContent.getReplacement());
        }
        return text;
    }

    public void writeToFile(File file) throws IOException {
        String content = replace();
        FileUtils.writeFile(content, file);
    }
}
