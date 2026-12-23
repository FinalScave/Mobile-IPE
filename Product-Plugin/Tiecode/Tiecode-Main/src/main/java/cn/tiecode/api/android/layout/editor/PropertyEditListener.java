package cn.tiecode.api.android.layout.editor;

/**
 * 属性编辑监听器
 * @author Scave
 */
public interface PropertyEditListener {
    void onSuccess();
    void onFail(String error);
}
