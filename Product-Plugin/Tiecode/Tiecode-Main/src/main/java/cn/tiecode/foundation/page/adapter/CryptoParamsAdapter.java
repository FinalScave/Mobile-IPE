package cn.tiecode.foundation.page.adapter;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.android.ui.widget.editor.QiCodeEditor;

import cn.tiecode.foundation.page.CryptoPage;

public class CryptoParamsAdapter extends PagerAdapter {
    public final static int POSITION_CONTENT = 0; // 内容界面索引
    public final static int POSITION_KEY = 1; // 密钥界面索引
    public final static int PARAM_COUNT = 2;
    private final CryptoPage page;
    private final int modePosition;

    public CryptoParamsAdapter(CryptoPage page, int modePosition) {
        this.page = page;
        this.modePosition = modePosition;
    }

    @Override
    public int getCount() {
        return PARAM_COUNT;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @SuppressLint("InflateParams")
    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        QiCodeEditor editor = new QiCodeEditor(page.getActivity());
        initViews(editor, position);
        initViewStyles(editor);
        container.addView(editor);
        return editor;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeViewAt(position);
    }

    private void initViews(QiCodeEditor editor, int position) {
        if (modePosition == CryptoModesAdapter.POSITION_ENCRYPT) {
            if (position == POSITION_CONTENT) {
                page.setEncryptContentEditor(editor);
            } else {
                page.setEncryptKeyEditor(editor);
            }
        } else {
            if (position == POSITION_CONTENT) {
                page.setDecryptContentEditor(editor);
            } else {
                page.setDecryptKeyEditor(editor);
            }
        }
    }

    private void initViewStyles(QiCodeEditor editor) {
        EditorThemeService service = Platform.getService(DomainServiceKeys.EDITOR_THEME);
        editor.setTheme(service.getTheme());
    }
}