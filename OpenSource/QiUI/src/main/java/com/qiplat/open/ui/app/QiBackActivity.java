package com.qiplat.open.ui.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.module.QiView;
import com.qiplat.open.ui.module.bar.QiToolBar;
import com.qiplat.open.ui.module.layout.QiLinearLayout;

/**
 * 二级页面用的back
 * @author Tiecode Project Team
 */
public abstract class QiBackActivity extends QiActivity {

    protected ProgressBar progressBar;
    private AppCompatTextView barTitleView;
    protected AppCompatTextView backTextView;
    private QiToolBar topToolbar;
    private QiView topBarHeader;
    private String backText;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.backText = getIntent().getStringExtra(BACK_TITLE_KEY);
        if (backText == null) {
            backText = getString(R.string.title_back);
        }
    }

    @Override
    public void initialize(int layoutId, String title) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View contentView = inflater.inflate(layoutId, null);
        this.initialize(contentView, title);
    }

    @Override
    public void initialize(int layoutId, int titleResId) {
        this.initialize(layoutId, getString(titleResId));
    }

    public void initialize(@LayoutRes int layoutId, String title, View.OnClickListener backListener) {
        this.initialize(layoutId, title);
        backTextView.setOnClickListener(backListener);
    }

    @Override
    public void initialize(@NonNull View view, int titleResId) {
        this.initialize(view, getString(titleResId));
    }

    @Override
    public void initialize(@NonNull View view, String title) {
        // 加载布局
        LayoutInflater inflater = LayoutInflater.from(this);
        View layout = inflater.inflate(R.layout.local_top_back_layout, null);
        QiLinearLayout contentContainer = layout.<QiLinearLayout>findViewById(R.id.common_layout_content);
        contentContainer.addView(view, -1, -1);
        setContentView(layout);
        // 初始化组件
        this.barTitleView = findViewById(R.id.top_bar_title);
        this.progressBar = findViewById(R.id.top_bar_progress);
        this.backTextView = findViewById(R.id.top_bar_back_text);
        this.topToolbar = findViewById(R.id.common_back_toolbar);

        // 设置信息
        this.mSetBackText(backText);
        this.mSetTitle(title);
        this.backTextView.setOnClickListener(v -> {
            this.mFinish();
        });
        this.mSetProgressVisibility(false);

        setSupportActionBar(topToolbar);
        //getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // 初始化界面
        this.initViews();
    }

    public void initialize(@NonNull View view, String title, View.OnClickListener backListener) {
        this.initialize(view, title);
        backTextView.setOnClickListener(backListener);
    }

    @Override
    public void recreate() {
        Intent intent = new Intent(this, this.getClass());
        // 这里逻辑还需要进一步处理
        /*if (this.javaClass !== Main::class.java) {
            intent.putExtra(
                BACK_TITLE_KEY,
                mBackText.text.toString().replace(this.getString(R.string.icon_back), "")
            )
        }*/
        this.startActivity(intent);
        this.overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out);
        this.finish();
    }

    @Override
    public void onBackPressed() {
        this.mFinish();
    }

    @Override
    public void mSetTitle(String title) {
        barTitleView.setText(title);
    }

    @Override
    public String mGetTitle() {
        return barTitleView.getText().toString();
    }

    @Override
    public void mSetProgressVisibility(boolean visibility) {
        int visible = visibility ? View.VISIBLE : View.GONE;
        progressBar.setVisibility(visible);
    }

    @Override
    public View mGetTopBarView() {
        return topToolbar;
    }

    @SuppressLint("SetTextI18n")
    public void mSetBackText(String title) {
        String text = (title.length() <= 8) ? title : getString(R.string.title_back);
        backTextView.setText(this.getString(R.string.icon_back) + text);
    }

    public void showHeader(boolean visibility) {
        int visible = visibility ? View.VISIBLE : View.GONE;
        topBarHeader = findViewById(R.id.top_bar_header);
        topBarHeader.setVisibility(visible);
    }
}