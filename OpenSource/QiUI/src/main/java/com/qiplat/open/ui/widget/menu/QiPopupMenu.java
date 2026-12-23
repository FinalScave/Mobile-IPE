package com.qiplat.open.ui.widget.menu;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.util.DensityUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 菜单
 *
 * @author Scave
 */
public class QiPopupMenu extends PopupWindow {

    private final static int WIDTH = 120;
    private final static int WIDTH2 = 144;
    private final static int MARGIN = 12;
    private final static int MARGIN2 = 4;

    private static int WIDTH_DP;
    private static int WIDTH2_DP;
    private static int MARGIN_DP;
    private static int MARGIN2_DP;

    private final Context context;
    private final QiMenuAdapter menuAdapter;
    private final List<QiMenuItem> menuItems;

    private View atView;
    private View watchView;
    private Point showPoint;
    private int screenWidth;

    private OnMenuItemClickListener listener;

    public QiPopupMenu(@NonNull Context context) {
        super(context);
        this.context = context;
        this.menuItems = new ArrayList<>();
        this.menuAdapter = new QiMenuAdapter(context, menuItems);
        initView();
    }

    @SuppressLint({"InflateParams", "UseCompatLoadingForDrawables"})
    private void initView() {
        setAnimationStyle(R.style.QiUI_MenuAnimationLTR);
        setOutsideTouchable(true);
        setFocusable(true);
        setBackgroundDrawable(context.getDrawable(R.drawable.bac_menu_card));
        setElevationDP(6);

        View rootView = LayoutInflater.from(context).inflate(R.layout.widget_menu_content, null);
        setContentView(rootView);

        ListView menuListView = rootView.findViewById(R.id.menu_content_list);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            menuListView.setDivider(new ColorDrawable(context.getColor(R.color.textColorSecondary)));
        } else {
            menuListView.setDivider(new ColorDrawable(context.getResources().getColor(R.color.textColorSecondary)));
        }
        //menuListView.setDividerHeight(DensityUtils.dipToPx(context, 1));

        menuListView.setAdapter(menuAdapter);
        menuListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                if (listener != null && menuItems.get(i).isEnabled()) {
                    listener.onMenuItemClick(getItem(i));
                }
                dismiss();
            }
        });

        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        this.screenWidth = metrics.widthPixels;
        WIDTH_DP = DensityUtils.dipToPx(context, WIDTH);
        WIDTH2_DP = DensityUtils.dipToPx(context, WIDTH2);
        MARGIN_DP = DensityUtils.dipToPx(context, MARGIN);
        MARGIN2_DP = DensityUtils.dipToPx(context, MARGIN2);
    }

    /*private void setStyleInternal(int x) {
        if (x > screenWidth) {
            setAnimationStyle(R.style.TieMenuAnimationRTL);
        } else {
            setAnimationStyle(R.style.TieMenuAnimationLTR);
        }
    }*/

    private boolean hasIcon() {
        for (QiMenuItem menuItem : menuItems) {
            if (menuItem.getIcon() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * 在指定位置显示
     * @param parent 所依赖父控件
     * @param x 显示的横坐标
     * @param y 显示的纵坐标
     */
    public final void showAtLocation(View parent, int x, int y) {
        if (hasIcon()) {
            setWidth(WIDTH2_DP);
        } else {
            setWidth(WIDTH_DP);
        }
        menuAdapter.notifyDataSetChanged();
        super.showAtLocation(parent, Gravity.TOP | Gravity.LEFT, x, y);
    }

    /**
     * 显示菜单
     */
    public final void show() {
        if (hasIcon()) {
            setWidth(WIDTH2_DP);
        } else {
            setWidth(WIDTH_DP);
        }
        menuAdapter.notifyDataSetChanged();
        if (this.showPoint != null && this.watchView != null) {
            //int x = (int) watchView.getX();
            showAsDropDown(watchView, showPoint.x, showPoint.y, Gravity.BOTTOM);
        } else {
            //int x = (int) atView.getX();
            showAsDropDown(atView, DensityUtils.dipToPx(context, 18), 0);
        }
    }

    public final QiPopupMenu addItem(QiMenuItem item) {
        menuItems.add(item);
        return this;
    }

    public final QiPopupMenu setItems(List<? extends QiMenuItem> items) {
        menuItems.clear();
        menuItems.addAll(items);
        return this;
    }

    public final QiPopupMenu setItems(QiMenuItem[] items) {
        menuItems.clear();
        Collections.addAll(menuItems, items);
        return this;
    }

    public final void removeItem(int index) {
        menuItems.remove(index);
    }

    public Iterable<QiMenuItem> getItems() {
        return menuItems;
    }

    public final void removeItems(Collection<QiMenuItem> items) {
        menuItems.removeAll(items);
    }

    public final QiMenuItem getItem(int index) {
        return menuItems.get(index);
    }

    /**
     * 设置菜单项布局
     * @param binder TieMenuItemBinder实例
     */
    public QiPopupMenu setMenuItemLayout(MenuItemBinder binder) {
        this.menuAdapter.setLayout(binder);
        return this;
    }

    /**
     * 设置背景阴影程度
     *
     * @param elevationDP 阴影度DP
     * @return 返回本对象
     */
    public final QiPopupMenu setElevationDP(float elevationDP) {
        setElevation(DensityUtils.dipToPx(context, elevationDP));
        return this;
    }

    /**
     * 指定菜单显示的标向View
     *
     * @param view 目标View对象
     * @return 返回当前对象
     */
    public final QiPopupMenu atView(View view) {
        this.atView = view;
        return this;
    }

    /**
     * 指定菜单显示要监听的位置所指向的View
     *
     * @param view 目标View对象
     * @return 返回当前对象
     */
    public final QiPopupMenu watchView(View view) {
        this.watchView = view;
        watchView.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (showPoint == null || motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    int[] tmp = new int[2];
                    view.getLocationInWindow(tmp);
                    showPoint = new Point(
                            (int) (motionEvent.getRawX() - tmp[0]),
                            (int) (motionEvent.getRawY() - tmp[1])
                    );
                }
                return false;
            }
        });
        return this;
    }

    public final QiPopupMenu setOnMenuItemClickListener(OnMenuItemClickListener listener) {
        this.listener = listener;
        return this;
    }

    static class QiMenuAdapter extends BaseAdapter {

        private final Context context;
        private final List<QiMenuItem> menuItems;
        private MenuItemBinder binder;

        public QiMenuAdapter(Context context, List<QiMenuItem> menuItems) {
            this.context = context;
            this.menuItems = menuItems;
            this.binder = new DefaultLayout();
        }

        public void setLayout(MenuItemBinder binder) {
            this.binder = binder;
        }

        @Override
        public int getCount() {
            return menuItems.size();
        }

        @Override
        public QiMenuItem getItem(int i) {
            return menuItems.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @SuppressLint("InflateParams")
        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder holder;
            if (view == null) {
                holder = new ViewHolder();
                view = binder.getRootView(context);
                holder.rootView = view;
                holder.iconView = binder.getIconView();
                holder.titleView = binder.getTitleView();
                holder.iconRootView = binder.getIconRootView();
                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }
            QiMenuItem item = getItem(i);
            if (hasIcon()) {
                setMarginLeft(holder.titleView, 0);
                holder.iconRootView.setVisibility(View.VISIBLE);
            } else {
                setMarginLeft(holder.titleView, MARGIN_DP);
                holder.iconRootView.setVisibility(View.GONE);
            }
            holder.iconView.setImageDrawable(item.getIcon());
            holder.titleView.setText(item.getTitle());

            binder.onBindItem(item, holder.rootView);
            return view;
        }

        private void setMarginLeft(View view, int margin) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            params.leftMargin = margin;
            view.setLayoutParams(params);
        }

        private boolean hasIcon() {
            for (QiMenuItem menuItem : menuItems) {
                if (menuItem.getIcon() != null) {
                    return true;
                }
            }
            return false;
        }
    }

    static class ViewHolder {
        View rootView;
        View iconRootView;
        ImageView iconView;
        TextView titleView;
    }

    public static class DefaultLayout implements MenuItemBinder {

        private View rootView;

        @SuppressLint("InflateParams")
        @Override
        public View getRootView(@NonNull Context context) {
            this.rootView = LayoutInflater.from(context).inflate(R.layout.item_menu, null);
            return rootView;
        }

        @Override
        public TextView getTitleView() {
            return rootView.findViewById(R.id.menu_item_title);
        }

        @Override
        public ImageView getIconView() {
            return rootView.findViewById(R.id.menu_item_icon);
        }

        @Override
        public View getIconRootView() {
            return rootView.findViewById(R.id.menu_item_icon_root);
        }

        @Override
        public void onBindItem(QiMenuItem item, View contentView) {
            // do nothing
        }
    }

    public interface OnMenuItemClickListener {
        /**
         * 菜单被单击时触发该事件
         *
         * @param item  菜单项
         */
        void onMenuItemClick(QiMenuItem item);
    }
}
