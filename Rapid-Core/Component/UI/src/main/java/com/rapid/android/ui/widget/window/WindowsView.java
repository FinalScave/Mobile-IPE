package com.rapid.android.ui.widget.window;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.android.ui.R;
import com.rapid.android.ui.widget.notification.BannerView;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.qiplat.open.ui.module.viewpager.QiViewPager;
import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.android.ui.widget.menu.DynamicActionMenuManager;
import com.qiplat.open.ui.widget.tab.QiTabLayout;
import com.rapid.android.ui.widget.window.adapter.WindowAdapter;
import com.rapid.api.component.widget.window.DataSavable;
import com.rapid.api.component.widget.window.LifecycleCallable;
import com.rapid.api.component.widget.window.Navigable;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.window.TabMenuAction;
import com.rapid.framework.data.notification.Banner;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFilePointer;
import com.rapid.framework.service.menu.MenuService;
import com.rapid.util.Pair;
import com.qiplat.open.ui.util.DensityUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 多窗口编辑器视图
 *
 * @author Scave
 */
public final class WindowsView extends LinearLayoutCompat
        implements LifecycleCallable, Windows {

    private final List<Window> windows = new ArrayList<>();
    private final Context context;
    private QiTabLayout tabLayout;
    private QiViewPager viewPager;
    private WindowAdapter adapter;
    private QiLinearLayout emptyView;
    private BannerView bannerView;
    private int currentPosition;
    private ChanneledWindowFactory windowFactory;
    private WindowLifecycleListener lifecycleListener;
    private OnKeyboardChangeListener keyboardChangedListener;
    private int mHeight = -1;
    private boolean navMode;
    private DynamicActionMenuManager<Window> menuManager;

    public WindowsView(@NonNull Context context) {
        this(context, null);
    }

    public WindowsView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WindowsView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    @Override
    public boolean hadOpened(VirtualFile virtualFile) {
        return getVirtualFileIndex(virtualFile) != -1;
    }

    @Override
    public void updateVirtualFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
        int index = getVirtualFileIndex(oldVirtualFile);
        if (index != -1) {
            Window window = getWindowAt(index);
            window.updateVirtualFile(newVirtualFile);
            tabLayout.updateTitle(index, window.getName());
        }
    }

    @Override
    public void removeAllWindows() {
        final List<Window> finalWindows = new ArrayList<>(windows);
        for (Window window : finalWindows) {
            removeWindow(window);
        }
    }

    @Override
    public void removeWindowsExclude(Window window) {
        final List<Window> finalWindows = new ArrayList<>(windows);
        for (Window finalWindow : finalWindows) {
            if (finalWindow == window) {
                continue;
            }
            removeWindow(finalWindow);
        }
    }

    @Override
    public void removeWindow(Window window) {
        int index = windows.indexOf(window);
        if (index != -1) {
            tabLayout.removeTabAt(index);
        }
    }

    @Override
    public Window openWindow(VirtualFile virtualFile) {
        return openWindow(virtualFile, Window.CHANNEL_DEFAULT);
    }

    @Override
    public Window openWindow(VirtualFile virtualFile, String channel) {
        Pair<Integer, VirtualFile> pair = resolveVirtualFileIndex(virtualFile);
        int index = pair.key;
        if (index != -1) {
            tabLayout.selectTab(index);
            return getWindowAt(index);
        } else {
            Window window;
            VirtualFile realVirtualFile = pair.value;
            if (windowFactory != null) {
                window = windowFactory.createWindow(realVirtualFile, channel);
            } else {
                window = new QiCodeEditor(context);
            }
            window.openVirtualFile(realVirtualFile);
            addWindow(window);
            if (lifecycleListener != null) {
                lifecycleListener.onWindowAdd(window);
            }
            return window;
        }
    }

    private void addWindow(Window window) {
        windows.add(window);
        adapter.notifyDataSetChanged();
        tabLayout.addTab(window.getName());
    }

    @Override
    public void removeWindow(VirtualFile virtualFile) {
        int index = getVirtualFileIndex(virtualFile);
        if (index != -1) {
            tabLayout.removeTabAt(index);
        }
    }

    @Override
    public void saveActive() {
        Window window = getActiveWindow();
        if (window instanceof DataSavable) {
            ((DataSavable) window).save();
        }
    }

    @Override
    public void saveAll() {
        for (int i = 0; i < windows.size(); i++) {
            Window window = windows.get(i);
            if (window instanceof DataSavable) {
                ((DataSavable) window).save();
            }
        }
    }

    @Override
    public void closeAll() {
        windows.clear();
        adapter.notifyDataSetChanged();
        tabLayout.removeAllTabs();
    }

    @Override
    public void showBanner(NotificationLevel level, Banner banner) {
        showBanner(level, banner, 0);
    }

    @Override
    public void showBanner(NotificationLevel level, Banner banner, long time) {
        checkBannerParams();
        bannerView.show(level, banner);
        if (time > 0) {
            bannerView.postDelayed(this::hideBanner, time);
        }
    }

    @Override
    public boolean isBannerShowing() {
        return bannerView.getVisibility() == View.VISIBLE;
    }

    @Override
    public void hideBanner() {
        bannerView.setVisibility(View.GONE);
    }

    private Window getWindowAt(int position) {
        return windows.get(position);
    }

    @Override
    public Window findWindow(VirtualFile virtualFile) {
        int index = getVirtualFileIndex(virtualFile);
        if (index != -1) {
            return windows.get(index);
        }
        return null;
    }

    @Override
    public Window getActiveWindow() {
        if (!windows.isEmpty()) {
            return windows.get(currentPosition);
        }
        return null;
    }

    @Override
    public List<Window> getWindowList() {
        return windows;
    }

    @Override
    public int getWindowCount() {
        return windows.size();
    }

    @Override
    public void setWindowFactory(ChanneledWindowFactory factory) {
        this.windowFactory = factory;
    }

    @Override
    public void setTabMenus(MenuService<? extends TabMenuAction> menuProvider) {
        this.menuManager = new DynamicActionMenuManager<>(context, menuProvider);
        menuManager.createPopupMenus();
    }

    @Override
    public void onPause() {
        for (Window window : windows) {
            if (window instanceof LifecycleCallable) {
                ((LifecycleCallable) window).onPause();
            }
        }
    }

    @Override
    public void onResume() {
        for (Window window : windows) {
            if (window instanceof LifecycleCallable) {
                ((LifecycleCallable) window).onResume();
            }
        }
    }

    @Override
    public void startNavigation() {
        navMode = true;
        for (Window window : windows) {
            if (window instanceof Navigable) {
                ((Navigable) window).startNavigation();
            }
        }
    }

    @Override
    public void finishNavigation() {
        navMode = false;
        for (Window window : windows) {
            if (window instanceof Navigable) {
                ((Navigable) window).finishNavigation();
            }
        }
    }

    @Override
    public boolean isNavigationMode() {
        return navMode;
    }

    @Override
    public void setWindowLifecycleListener(WindowLifecycleListener lifecycleListener) {
        this.lifecycleListener = lifecycleListener;
    }

    @Override
    public void setOnKeyboardChangeListener(OnKeyboardChangeListener keyboardChangedListener) {
        this.keyboardChangedListener = keyboardChangedListener;
    }

    private void checkBannerParams() {
        MarginLayoutParams params = (MarginLayoutParams) bannerView.getLayoutParams();
        if (windows.isEmpty()) {
            params.topMargin = 0;
        } else {
            params.topMargin = DensityUtils.dipToPx(context, 40);
        }
        bannerView.setLayoutParams(params);
    }

    private void checkBannerLayout() {
        if (!isBannerShowing()) {
            return;
        }
        checkBannerParams();
    }

    private void checkIfEmpty() {
        if (windows.size() == 0) {
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }

    private int getVirtualFileIndex(VirtualFile virtualFile) {
        VirtualFile realVirtualFile = virtualFile;
        if (virtualFile instanceof VirtualFilePointer) {
            realVirtualFile = ((VirtualFilePointer) virtualFile).getPointedFile();
        }
        for (int i = 0, size = windows.size(); i < size; i++) {
            VirtualFile windowVirtualFile = windows.get(i).getVirtualFile();
            if (realVirtualFile.equals(windowVirtualFile)) {
                return i;
            }
        }
        return -1;
    }

    private Pair<Integer, VirtualFile> resolveVirtualFileIndex(VirtualFile virtualFile) {
        VirtualFile realVirtualFile = virtualFile;
        if (virtualFile instanceof VirtualFilePointer) {
            realVirtualFile = ((VirtualFilePointer) virtualFile).getPointedFile();
        }
        for (int i = 0, size = windows.size(); i < size; i++) {
            VirtualFile windowVirtualFile = windows.get(i).getVirtualFile();
            if (realVirtualFile.equals(windowVirtualFile)) {
                return new Pair<>(i, realVirtualFile);
            }
        }
        return new Pair<>(-1, realVirtualFile);
    }

    private void initView() {
        LayoutInflater.from(context).inflate(R.layout.widget_multiple_window, this, true);
        emptyView = findViewById(R.id.multi_window_empty);
        bannerView = findViewById(R.id.multi_window_message);
        tabLayout = findViewById(R.id.multi_window_tab);
        viewPager = findViewById(R.id.multi_window_viewpager);
        viewPager.setScrollEnabled(false);
        viewPager.setAdapter(adapter = new WindowAdapter(windows));
        viewPager.addOnPageChangeListener(new MultiPageChangeListener());
        tabLayout.setOnTabCloseListener(index -> {
            Window window = getWindowAt(index);
            if (lifecycleListener != null) {
                lifecycleListener.onWindowRemove(window);
            }
            window.onClose();
            windows.remove(index);
            adapter.notifyDataSetChanged();
            checkIfEmpty();
            checkBannerLayout();
        });
        tabLayout.setOnTabSelectedListener((tabView, index) -> {
            viewPager.showPage(index);
            if (lifecycleListener != null) {
                lifecycleListener.onWindowSelect(getWindowAt(index));
            }
            checkIfEmpty();
            checkBannerLayout();
        });
        tabLayout.setOnTabLongPressListener((tabView, index) -> {
            if (menuManager == null) {
                return;
            }
            menuManager.showMenuAt(tabView, getWindowAt(index));
        });
        viewPager.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (mHeight == -1 && bottom > 0) {
                mHeight = bottom;
            }
            if (keyboardChangedListener != null && oldBottom > 0) {
                keyboardChangedListener.onKeyboardChange(mHeight != bottom);
            }
        });
    }

    class MultiPageChangeListener implements QiViewPager.OnPageChangeListener {
        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        }

        @Override
        public void onPageSelected(int position) {
            currentPosition = position;
        }

        @Override
        public void onPageScrollStateChanged(int state) {
        }
    }
}
