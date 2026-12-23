package com.rapid.api.project.structure;

import com.rapid.framework.data.document.Position;

/**
 * 工程结构代码导航项
 * @author Scave
 */
public interface PSNavigation extends PSExpandableObject {

    boolean hasChildren();

    Position getPosition();
}
