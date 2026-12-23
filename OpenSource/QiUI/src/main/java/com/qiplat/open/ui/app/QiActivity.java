package com.qiplat.open.ui.app;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.util.Pair;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.qiplat.open.ui.R;

/**
 * @author Tiecode Project Team
 * 所有Activity的基类 包含顶部栏(进度条、返回、标题) 浮动按钮
 */
public abstract class QiActivity extends AppCompatActivity {
    /**
     * 返回键标题键名定义
     */
    public final static String BACK_TITLE_KEY = "back_title";

    public View mGetTopBarView() {
        return null;
    }

    protected abstract void initViews();

    public abstract void mSetTitle(String title);

    public abstract String mGetTitle();

    public abstract void mSetProgressVisibility(boolean visibility);

    public QiActivity(){}

    @Override
    public void recreate() {
        Intent intent = new Intent(this, this.getClass());
        this.startActivity(intent);
        this.overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out);
        this.finish();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    public void initialize(@LayoutRes int layoutId, String title) {
        setContentView(layoutId);
        setTitle(title);
        this.initViews();
    }

    public void initialize(@LayoutRes int layoutId, @StringRes int titleResId) {
        this.initialize(layoutId, getString(titleResId));
    }

    public void initialize(@NonNull View view, String title) {
        setContentView(view);
        setTitle(title);
        this.initViews();
    }

    public void initialize(@NonNull View view, @StringRes int titleResId) {
        this.initialize(view, getString(titleResId));
    }

    @SuppressWarnings("unchecked")
    public void mStartActivity(Intent intent, Pair<View, String>... pairs) {
        intent.putExtra(BACK_TITLE_KEY, mGetTitle());
        startActivity(
                intent,
                ActivityOptions.makeSceneTransitionAnimation(
                        this, pairs
                ).toBundle()
        );
    }

    public void mStartActivityForResult(Intent intent, int requestCode, Pair<View, String>... pairs) {
        intent.putExtra(BACK_TITLE_KEY, mGetTitle());
        Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(this, pairs).toBundle();
        startActivityForResult(intent, requestCode, bundle);
    }

    public void mFinish() {
        finishAfterTransition();
    }

    protected void toast(String content) {
        Toast.makeText(this, content, Toast.LENGTH_SHORT).show();
    }

    protected void toast(@StringRes int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}