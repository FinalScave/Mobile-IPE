package com.rapid.framework.event;

import com.rapid.framework.data.registry.DefaultListRegistry;

public class DefaultEventRegistry<T extends Event> extends DefaultListRegistry<T>
        implements EventRegistry<T> {
}
