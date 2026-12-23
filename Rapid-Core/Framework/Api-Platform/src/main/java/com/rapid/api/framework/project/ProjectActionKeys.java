package com.rapid.api.framework.project;

import com.rapid.api.framework.project.primary.OpenProjectAction;
import com.rapid.framework.data.Key;

/**
 * 项目相关动作的键名定义
 * @author Scave
 */
public interface ProjectActionKeys {
    /**
     * 打开工程的动作
     */
    Key<OpenProjectAction> OPEN_PROJECT = new Key<>(OpenProjectAction.class);
}
