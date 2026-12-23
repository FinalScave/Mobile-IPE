package com.rapid.api.component.broadcast;

import com.rapid.api.component.Actionable;

/**
 * 可操作的信息接收器对象接口
 * @author Scave
 */
public interface ActionableReceiver extends Actionable {
    /**
     * 获取结果码
     * @return 结果码
     */
    int getResultCode();
}
