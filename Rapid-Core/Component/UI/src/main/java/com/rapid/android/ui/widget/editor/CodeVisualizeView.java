package com.rapid.android.ui.widget.editor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;

import com.rapid.android.ui.R;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.window.CodeVisualizable;
import com.rapid.api.component.widget.window.Navigable;
import com.rapid.api.component.widget.window.StateRecoverable;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;
import com.qiplat.open.ui.util.DensityUtils;

import java.io.File;
import java.util.List;

/**
 * 代码与可视化视图
 *
 * @author Scave
 */
public abstract class CodeVisualizeView<S extends VisualizeState> extends RelativeLayout
        implements CodeVisualizable, Navigable, StateRecoverable<S> {

    private final static int BUTTON_SIZE = 36;
    private final static int BUTTON_MARGIN = 8;
    private final static int IMG_PADDING = 8;

    private QiCodeEditor editor;
    private View visualizeView;
    private AppCompatImageView editButton;
    private AppCompatImageView visualizeButton;
    private Drawable controlBac1;
    private Drawable controlBac2;

    protected boolean editMode = true;
    protected boolean navMode;
    protected VirtualFile virtualFile;

    public CodeVisualizeView(@NonNull Context context) {
        super(context);
        initView(context);
    }

    @SuppressLint("ResourceType")
    public void initView(Context context) {
        controlBac1 = ContextCompat.getDrawable(context, R.drawable.bac_visualize_control);
        controlBac2 = ContextCompat.getDrawable(context, R.drawable.bac_visualize_control2);
        //初始化编辑器
        this.editor = new QiCodeEditor(context);
        addView(editor, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);

        //初始化可视化视图
        this.visualizeView = createVisualizeView(context);
        addView(visualizeView, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        visualizeView.setVisibility(View.GONE);

        //初始化可视化按钮
        int size = DensityUtils.dipToPx(context, BUTTON_SIZE);
        int margin = DensityUtils.dipToPx(context, BUTTON_MARGIN);
        int padding = DensityUtils.dipToPx(context, IMG_PADDING);
        this.visualizeButton = new AppCompatImageView(context);
        visualizeButton.setId(123);
        visualizeButton.setPadding(padding, padding, padding, padding);
        visualizeButton.setScaleType(ImageView.ScaleType.FIT_XY);
        visualizeButton.setImageResource(R.drawable.ic_editor_mode_visualize);
        LayoutParams visualParams = new LayoutParams(size, size);
        visualParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        visualParams.rightMargin = margin;
        addView(visualizeButton, visualParams);
        visualizeButton.setOnClickListener(v -> {
            changeToVisualizeMode();
        });

        //初始化编辑按钮
        this.editButton = new AppCompatImageView(context);
        editButton.setScaleType(ImageView.ScaleType.FIT_XY);
        editButton.setImageResource(R.drawable.ic_editor_mode_code);
        editButton.setPadding(padding, padding, padding, padding);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            editButton.setForeground(controlBac2);
        }
        LayoutParams editParams = new LayoutParams(size, size);
        editParams.addRule(RelativeLayout.LEFT_OF, 123);
        editParams.rightMargin = margin;
        addView(editButton, editParams);
        editButton.setOnClickListener(v -> {
            changeToEditMode();
        });
    }

    private void changeToVisualizeMode() {
        if (isVisualizeMode()) {
            return;
        }
        this.editMode = false;
        visualizeView.setVisibility(View.VISIBLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            visualizeButton.setForeground(controlBac2);
            editButton.setForeground(controlBac1);
        }
        editor.setVisibility(View.GONE);
        gotoVisualizeMode();
    }

    private void changeToEditMode() {
        if (isEditMode()) {
            return;
        }
        this.editMode = true;
        editor.setVisibility(View.VISIBLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            visualizeButton.setForeground(controlBac1);
            editButton.setForeground(controlBac2);
        }
        visualizeView.setVisibility(View.GONE);
        gotoEditMode();
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public void loadState(S state) {
        editor.loadState(state);
        if (state.editMode) {
            changeToEditMode();
        } else {
            changeToVisualizeMode();
        }
    }

    @Override
    public void setTheme(EditorTheme theme) {
        editor.setTheme(theme);
    }

    @Override
    public CharSequence getText() {
        return editor.getText();
    }

    @Override
    public void setTextFromFile(File file) {
        editor.setTextFromFile(file);
    }

    @Override
    public void setText(CharSequence text) {
        editor.setText(text);
    }

    @Override
    public CharSequence getSelectedText() {
        return editor.getSelectedText();
    }

    @Override
    public void selectAll() {
        editor.selectAll();
    }

    @Override
    public void copyText() {
        editor.copyText();
    }

    @Override
    public void cutText() {
        editor.cutText();
    }

    @Override
    public void setLanguage(Language language) {
        editor.setLanguage(language);
    }

    @Override
    public Language getLanguage() {
        return editor.getLanguage();
    }

    @Override
    public int getContentVersion() {
        return editor.getContentVersion();
    }

    @Override
    public Position getCursorPosition() {
        return editor.getCursorPosition();
    }

    @Override
    public DocumentPosition getCursorDocumentPosition() {
        return editor.getCursorDocumentPosition();
    }

    @Override
    public DocumentRange getCursorDocumentRange() {
        return editor.getCursorDocumentRange();
    }

    @Override
    public List<Diagnostic> queryCursorDiagnostics() {
        return editor.queryCursorDiagnostics();
    }

    @Override
    public void showInspiration() {
        editor.showInspiration();
    }

    @Override
    public void setInspirationListener(OnClickListener listener) {
        editor.setInspirationListener(listener);
    }

    @Override
    public void showHover(Hover hover) {
        editor.showHover(hover);
    }

    @Override
    public void showSignatureHelp(SignatureHelp signature) {
        editor.showSignatureHelp(signature);
    }

    @Override
    public void showDiagnostics(List<Diagnostic> diagnostics) {
        editor.showDiagnostics(diagnostics);
    }

    @Override
    public void showDocumentLinks(List<DocumentSymbol> links) {
        editor.showDocumentLinks(links);
    }

    @Override
    public void hidePanels() {
        editor.hidePanels();
    }

    @Override
    public void setDisablePanels(boolean disabled) {
        editor.setDisablePanels(disabled);
    }

    @Override
    public void doTextEdits(List<TextEdit> edits) {
        editor.doTextEdits(edits);
    }

    @Override
    public void highlights(List<DocumentHighlight> highlights) {
        editor.highlights(highlights);
    }

    @Override
    public void onClose() {
        editor.onClose();
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        editor.openVirtualFile(virtualFile);
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        editor.updateVirtualFile(virtualFile);
    }

    @Override
    public void startNavigation() {
        editor.startNavigation();
        this.navMode = true;
    }

    @Override
    public void finishNavigation() {
        editor.finishNavigation();
        this.navMode = false;
    }

    @Override
    public boolean isNavigationMode() {
        return this.navMode;
    }

    @Override
    public boolean isEditMode() {
        return this.editMode;
    }

    @Override
    public boolean isVisualizeMode() {
        return !this.editMode;
    }

    @Override
    public void gotoPosition(int line, int column) {
        if (isEditMode()) {
            editor.gotoPosition(line, column);
        }
    }

    @Override
    public void undo() {
        if (isEditMode()) {
            editor.undo();
        }
    }

    @Override
    public void redo() {
        if (isEditMode()) {
            editor.redo();
        }
    }

    @Override
    public void paste(CharSequence text) {
        if (isEditMode()) {
            editor.paste(text);
        }
    }

    @Override
    public void pasteText() {
        if (isEditMode()) {
            editor.pasteText();
        }
    }

    @Override
    public void format() {
        if (isEditMode()) {
            editor.format();
        }
    }

    @Override
    public void copyLine() {
        if (isEditMode()) {
            editor.copyLine();
        }
    }

    @Override
    public void deleteLine() {
        if (isEditMode()) {
            editor.deleteLine();
        }
    }

    @Override
    public boolean canReplace() {
        return isEditMode() && editor.canReplace();
    }

    @Override
    public void replaceThis(String replacement) {
        if (isEditMode()) {
            editor.replaceThis(replacement);
        }
    }

    @Override
    public void replaceAll(String replacement) {
        if (isEditMode()) {
            editor.replaceAll(replacement);
        }
    }

    @Override
    public void replaceAll(String replacement, Runnable whenFinished) {
        if (isEditMode()) {
            editor.replaceAll(replacement, whenFinished);
        }
    }

    @Override
    public void setSelection(int line, int column) {
        editor.setSelection(line, column);
    }

    @Override
    public void insertText(int line, int column, String text) {
        editor.insertText(line, column, text);
    }

    @Override
    public boolean canSearch() {
        return isEditMode() && editor.canSearch();
    }

    @Override
    public void search(String text) {
        if (isEditMode()) {
            editor.search(text);
        }
    }

    @Override
    public void search(String text, boolean ignoreCase, boolean useRegex) {
        if (isEditMode()) {
            editor.search(text, ignoreCase, useRegex);
        }
    }

    @Override
    public void stopSearch() {
        if (isEditMode()) {
            editor.stopSearch();
        }
    }

    @Override
    public boolean gotoPrevious() {
        if (isEditMode()) {
            return editor.gotoPrevious();
        }
        return false;
    }

    @Override
    public boolean gotoNext() {
        if (isEditMode()) {
            return editor.gotoNext();
        }
        return false;
    }

    @Override
    public void setEditable(boolean editable) {
        editor.setEditable(editable);
    }

    @Override
    public void hideSoftInput() {
        editor.hideSoftInput();
    }

    public abstract View createVisualizeView(Context context);

    public abstract void gotoEditMode();

    public abstract void gotoVisualizeMode();

    public QiCodeEditor getEditor() {
        return editor;
    }

    public VisualizeState getBaseState() {
        return new VisualizeState(
                getEditor().getCursor().getLeftLine(),
                getEditor().getCursor().getLeftColumn(),
                getEditor().getOffsetX(),
                getEditor().getOffsetY(),
                getEditor().getTextSizePx(),
                editMode
        );
    }
}
