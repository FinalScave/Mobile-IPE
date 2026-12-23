package com.rapid.api.framework.project.menu;

import com.rapid.framework.event.Event;

public interface ProjectMenuEvent extends Event {
    /**
     * 菜单被创建事件
     * @param provider 菜单
     */
    void onCreate(ProjectMenuService provider);
}
