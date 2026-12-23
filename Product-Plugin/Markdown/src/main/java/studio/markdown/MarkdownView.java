package studio.markdown;

import android.content.Context;
import android.widget.ScrollView;
import android.widget.TextView;

import com.rapid.api.Platform;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

import io.noties.markwon.Markwon;

public class MarkdownView extends ScrollView implements IMarkdownView {
    private TextView textView;
    private Markwon markwon;

    public MarkdownView(Context context) {
        super(context);
        initView(context);
    }

    private void initView(Context context) {
        this.markwon = Markwon.builder(context).build();
        setFillViewport(true);
        this.textView = new TextView(context);
        addView(textView, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
    }

    @Override
    public void loadMarkdown(String text) {
        markwon.setMarkdown(textView, text);
    }

    @Override
    public void loadMarkdownFromFile(File file) {
        try {
            String s = FileUtils.readFile(file);
            loadMarkdown(s);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void loadMarkdownFromAsset(String path) {
        loadMarkdownFromAsset(Platform.getApplicationContext(), path);
    }

    @Override
    public void loadMarkdownFromAsset(Context context, String path) {
        try {
            InputStream stream = context.getAssets().open(path);
            String text = StreamUtils.readStream(stream);
            loadMarkdown(text);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void loadMarkdownFromUrl(String url) {
        if (url.startsWith("file:")) {
            URI uri = URI.create(url);
            try {
                File file = new File(uri);
                loadMarkdownFromFile(file);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
    }
}
