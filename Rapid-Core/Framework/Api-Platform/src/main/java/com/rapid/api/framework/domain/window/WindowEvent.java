package com.rapid.api.framework.domain.window;

import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.annotation.Experimental;
import com.rapid.framework.annotation.Unstable;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.event.Event;

public interface WindowEvent extends Event {
    @Unstable
    @Experimental
    void onWindowCreate(Window window, VirtualFile virtualFile);

    void onWindowAdd(Window window);

    void onWindowSelect(Window window);

    void onWindowRemove(Window window);

    void onSave(Windows windows, boolean projectIsClosed);
}
