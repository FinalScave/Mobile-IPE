package com.rapid.api.component.designer;

import com.rapid.api.component.designer.element.Element;

public interface ElementTree {
    void setElements(Element rootNode);

    void activeElement(Element element);

    void resignCurrentElement();

    Element getCurrentElement();

    boolean isEmpty();

    void notifyElementChanged();

    void setOnElementSelectListener(OnElementSelectListener listener);

    void registerObserver(ElementTreeObserver observer);

    void unregisterObserver(ElementTreeObserver observer);

    interface OnElementSelectListener {
        void onSelect(Element element);
    }

    interface ElementTreeObserver {
        void onElementActive(Element element);

        void onElementResign(Element element);
    }
}
