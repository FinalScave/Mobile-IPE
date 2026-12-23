package com.rapid.android.ui.widget.menu;

import com.qiplat.open.ui.widget.menu.QiMenuItem;
import com.rapid.api.component.widget.menu.MenuItem;

class MenuItemDelegate extends QiMenuItem implements MenuItem {
    private final MenuItem delegate;

    public MenuItemDelegate(MenuItem item) {
        super(item.getTitle(), item.getIcon(), item.getId());
        this.delegate = item;
    }

    @Override
    public boolean isEnabled() {
        return delegate.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
    }
}
