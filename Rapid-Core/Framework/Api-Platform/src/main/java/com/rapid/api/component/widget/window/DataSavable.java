package com.rapid.api.component.widget.window;

/**
 * 可保存数据的视图接口
 * @author Scave
 */
public interface DataSavable {
    /**
     * 保存
     * @return 成功返回真，失败返回假
     */
    boolean save();
}
