package studio.markdown;

import android.content.Context;

import java.io.File;

public interface IMarkdownView {

    void loadMarkdown(String text);

    void loadMarkdownFromFile(File file);

    void loadMarkdownFromAsset(String path);

    void loadMarkdownFromAsset(Context context, String path);

    void loadMarkdownFromUrl(String url);
}
