package com.rapid.android.ui.widget.log;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;

import com.rapid.api.component.widget.log.LogView;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.logging.AndroidLogMessage;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.LogMessage;
import com.rapid.util.TraceUtils;
import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.link.HyperLink;

import java.util.LinkedList;
import java.util.Queue;

public class HyperLinkedLogView extends ScrollView implements LogView {
    private final static String TAG = HyperLinkedLogView.class.getSimpleName();
    private static final int MAX_RECORDS = 128;
    private static final int MAX_TEXT_LENGTH = 64 * 1024;

    private final Context context;
    private OnHyperLinkClickListener listener;
    private AppCompatTextView logTextView;
    private final Queue<Integer> records = new LinkedList<>();
    private final Runnable scrollToBottomRunnable = this::scrollToBottom;
    private boolean batching;
    private boolean scrollScheduled;
    private int linkColor = 0xff2196f3;

    public HyperLinkedLogView(Context context) {
        super(context);
        this.context = context;
        init();
    }

    public HyperLinkedLogView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        init();
    }

    public HyperLinkedLogView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        init();
    }

    public HyperLinkedLogView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.context = context;
        init();
    }

    private float getDistance(MotionEvent event) {
        float x = event.getX(0) - event.getX(1);
        float y = event.getY(0) - event.getY(1);
        return (float) Math.sqrt(x * x + y * y);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void init() {
        setSmoothScrollingEnabled(true);
        setScrollBarSize(0);
        //setFocusable(false);
        logTextView = new AppCompatTextView(context);
        logTextView.setLineSpacing(0, 1.3f);
        logTextView.setMaxEms(48);
        logTextView.setTextIsSelectable(true);
        logTextView.setPadding(DensityUtils.dipToPx(context, 10),
                DensityUtils.dipToPx(context, 10),
                DensityUtils.dipToPx(context, 10),
                DensityUtils.dipToPx(context, 10));
        logTextView.setTextSize(12f);
        logTextView.setTypeface(Typeface.MONOSPACE);
        logTextView.setMovementMethod(LinkMovementMethod.getInstance());
        logTextView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                scheduleScrollToBottom();
            }
        });
        /*logTextView.setOnFocusChangeListener((v, focused) -> {
            if (!focused) {
                logTextView.setTextIsSelectable(false);
            }
        });
        logTextView.setOnTouchListener((v, e) -> {
            logTextView.setTextIsSelectable(true);
            logTextView.requestFocus();
            return false;
        });*/
        addView(logTextView);
    }

    private void checkCount(int length) {
        records.add(length);
        if (!batching) {
            trimToRecordLimit();
        }
    }

    @Override
    public void sendLog(LogMessage message) {
        if (message.getName() == null) {
            if (message.getKind() == LogMessage.INFO) {
                logTextView.append(message.getInfo());
                logTextView.append("\n");
                checkCount(message.getInfo().length() + 1);
            } else {
                String text = message.getInfo() + "\n";
                SpannableStringBuilder spanBuilder = new SpannableStringBuilder(text);
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(getColorByLogType(message.getKind()));
                spanBuilder.setSpan(colorSpan, 0, text.length() - 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                logTextView.append(spanBuilder);
                checkCount(spanBuilder.length());
            }
        } else {
            String tmpText = message.getTime() + "  " + message.getTypeName()
                    + "/" + message.getName() + "  ";
            String text = tmpText + message.getInfo() + "\n";
            SpannableStringBuilder spanBuilder = new SpannableStringBuilder(text);
            ForegroundColorSpan colorSpan = new ForegroundColorSpan(getColorByLogType(message.getKind()));
            spanBuilder.setSpan(colorSpan, 0, text.length() - 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            logTextView.append(spanBuilder);
            checkCount(spanBuilder.length());
        }
    }

    @Override
    public void sendLog(Diagnostic<?> diagnostic) {
        String name = diagnostic.getName();
        String line = String.valueOf(diagnostic.getLineNumber());
        line = "第" + line + "行";
        String text = name + ":" + line + "\n" + diagnostic.getMessage() + "\n";
        SpannableStringBuilder spanBuilder = new SpannableStringBuilder(text);
        ForegroundColorSpan colorSpan = new ForegroundColorSpan(getColorByDiagnostic(diagnostic.getKind()));
        spanBuilder.setSpan(colorSpan, 0, text.length() - 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        //设置超链接
        int startIndex = 0;
        int endIndex = name.length() + line.length() + 1;
        DiagnosticLinkSpan linkSpan = new DiagnosticLinkSpan(diagnostic.asHyperLink());
        spanBuilder.setSpan(linkSpan, startIndex, endIndex, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        logTextView.append(spanBuilder);
        checkCount(spanBuilder.length());
    }

    @Override
    public void sendLog(Throwable throwable) {
        String text = TraceUtils.getString(throwable);
        SpannableStringBuilder spanBuilder = new SpannableStringBuilder(text);
        ForegroundColorSpan colorSpan = new ForegroundColorSpan(getColorByLogType(AndroidLogMessage.ERROR));
        spanBuilder.setSpan(colorSpan, 0, text.length() - 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        logTextView.append(spanBuilder);
        checkCount(spanBuilder.length());
    }

    @Override
    public void setOnHyperLinkClickListener(OnHyperLinkClickListener listener) {
        this.listener = listener;
    }

    @Override
    public void clear() {
        removeCallbacks(scrollToBottomRunnable);
        batching = false;
        scrollScheduled = false;
        logTextView.setText("");
        records.clear();
    }

    public void beginBatchUpdate() {
        batching = true;
    }

    public void endBatchUpdate() {
        batching = false;
        trimToRecordLimit();
        scheduleScrollToBottom();
    }

    private void trimToRecordLimit() {
        CharSequence sequence = logTextView.getText();
        int trimLength = 0;
        while (!records.isEmpty()
                && (records.size() > MAX_RECORDS || sequence.length() - trimLength > MAX_TEXT_LENGTH)) {
            Integer length = records.poll();
            if (length != null) {
                trimLength += length;
            }
        }
        if (trimLength <= 0) {
            return;
        }
        if (trimLength >= sequence.length()) {
            logTextView.setText("");
            records.clear();
        } else {
            logTextView.setText(sequence.subSequence(trimLength, sequence.length()));
        }
    }

    private void scheduleScrollToBottom() {
        if (scrollScheduled) {
            return;
        }
        scrollScheduled = true;
        post(scrollToBottomRunnable);
    }

    private void scrollToBottom() {
        scrollScheduled = false;
        fullScroll(FOCUS_DOWN);
    }

    public void setLinkColor(int linkColor) {
        this.linkColor = linkColor;
    }

    private int getColorByLogType(int type) {
        AppThemeService themeProvider = Rapid.getInstance().getService(CommonServiceKeys.APP_THEME);
        AppTheme appTheme = themeProvider.getTheme();
        switch (type) {
            case LogMessage.WARNING:
                return appTheme.getColor(AppTheme.COLOR_LOG_WARNING, 0xffff6300);
            case LogMessage.ERROR:
                return appTheme.getColor(AppTheme.COLOR_LOG_ERROR, 0xfffd0100);
            case LogMessage.DEBUG:
                return appTheme.getColor(AppTheme.COLOR_LOG_DEBUG, 0xff009900);
            default:
                return appTheme.getColor(AppTheme.COLOR_LOG_INFO,
                        appTheme.getColor(AppTheme.COLOR_TEXT_PRIMARY));
        }
    }

    private int getColorByDiagnostic(int type) {
        AppThemeService themeProvider = Rapid.getInstance().getService(CommonServiceKeys.APP_THEME);
        AppTheme appTheme = themeProvider.getTheme();
        switch (type) {
            case Diagnostic.KIND_WARNING:
            case Diagnostic.KIND_MANDATORY_WARNING:
                return appTheme.getColor(AppTheme.COLOR_LOG_WARNING, 0xffff6300);
            case Diagnostic.KIND_ERROR:
                return appTheme.getColor(AppTheme.COLOR_LOG_ERROR, 0xfffd0100);
            default:
                return appTheme.getColor(AppTheme.COLOR_LOG_INFO, 0xff009900);
        }
    }

    class DiagnosticLinkSpan extends ClickableSpan {

        private final HyperLink link;

        DiagnosticLinkSpan(HyperLink link) {
            this.link = link;
        }

        @Override
        public void onClick(@NonNull View widget) {
            if (listener != null) {
                listener.onHyperLinkClick(link);
            }
        }

        @Override
        public void updateDrawState(@NonNull TextPaint ds) {
            super.updateDrawState(ds);
            ds.setColor(linkColor);
        }
    }

}
