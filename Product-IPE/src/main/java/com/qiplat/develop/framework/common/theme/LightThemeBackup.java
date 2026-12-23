package com.qiplat.develop.framework.common.theme;

import android.graphics.drawable.Drawable;
import android.util.ArrayMap;

import com.rapid.api.framework.common.theme.base.BaseAppTheme;
import com.rapid.api.framework.common.theme.style.InputViewSetter;
import com.rapid.api.framework.common.theme.style.ItemViewSetter;
import com.rapid.api.framework.common.theme.style.PageViewSetter;
import com.rapid.api.framework.common.theme.style.ToolViewSetter;

import java.util.Map;

/**
 * 亮主题实现
 *
 * @author Scave
 */
public class LightThemeBackup extends BaseAppTheme {
    public final static String ID = "DefaultLightTheme";
    public final static String NAME = "亮色主题";

    private final static int colorPrimary = 0XFFF44336;
    private final static int colorPrimaryDark = 0XFFD32F2F;
    private final static int colorAccent = 0XFFF44336;
    private final static int colorButtonNormal = 0XFFFFFFFF;
    private final static int textColorPrimary = 0XFF212121;
    private final static int textColorSecondary = 0XFF757575;
    private final static int textColor = 0XFF212121;
    private final static int colorForeground = 0XFFE8E8E8;
    private final static int colorControlNormal = 0XFFFFFFFF;
    private final static int windowBackground = 0XFFF7F8F9;
    private final static int navigationBarColor = windowBackground;
    private final static int statusBarColor = colorButtonNormal;
    private final static int lightWhite = 0XFFffffff;
    private final static int lightWhiteTouch = 0XFFECECEC;
    private final static int transMainColor = 0X99E8E8E8;
    private final static int transMainTouch = 0X99d3d3d3;
    private final static int transMainDivider = 0X70e8e8e8;

    protected Map<Integer, Integer> colorMap = new ArrayMap<>();
    protected Map<String, Drawable> drawableMap = new ArrayMap<>();
/*

    public LightThemeBackup() {
        registerColors();
        registerDrawables();
    }
*/

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean isDarkTheme() {
        return false;
    }

    @Override
    public boolean isDarkStatusBar() {
        return false;
    }

    @Override
    public PageViewSetter getPageViewSetter() {
        return null;
    }

    @Override
    public ItemViewSetter getItemViewSetter() {
        return null;
    }

    @Override
    public ToolViewSetter getToolViewSetter() {
        return null;
    }

    @Override
    public InputViewSetter getInputViewSetter() {
        return null;
    }
/*
    @Override
    public int getColor(int attr) {
        Integer color = colorMap.get(attr);
        if (color == null) {
            color = getActivity().getResources().getColor(attr);
        }
        return color;
    }

    @Override
    public Drawable getDrawable(String key) {
        return drawableMap.get(key);
    }

    @Override
    public void putDrawable(String key, Drawable drawable) {
        drawableMap.put(key, drawable);
    }

    @Override
    public MainViewSetter getMainViewSetter() {
        return null;
    }

    private void registerColors() {
        colorMap.put(R.attr.colorPrimary, colorPrimary);
        colorMap.put(android.R.attr.colorPrimary, colorPrimary);
        colorMap.put(R.attr.colorPrimaryDark, colorPrimaryDark);
        colorMap.put(android.R.attr.colorPrimaryDark, colorPrimaryDark);
        colorMap.put(R.attr.colorAccent, colorAccent);
        colorMap.put(android.R.attr.colorAccent, colorAccent);
        colorMap.put(R.attr.colorButtonNormal, colorButtonNormal);
        colorMap.put(android.R.attr.colorButtonNormal, colorButtonNormal);
        colorMap.put(android.R.attr.textColorPrimary, textColorPrimary);
        colorMap.put(android.R.attr.textColorSecondary, textColorSecondary);
        colorMap.put(android.R.attr.textColor, textColor);
        colorMap.put(android.R.attr.colorForeground, colorForeground);
        colorMap.put(R.attr.colorControlNormal, colorControlNormal);
        colorMap.put(android.R.attr.colorControlNormal, colorControlNormal);
        colorMap.put(android.R.attr.windowBackground, windowBackground);
        colorMap.put(android.R.attr.navigationBarColor, navigationBarColor);
        colorMap.put(android.R.attr.statusBarColor, statusBarColor);
    }

    private void registerDrawables() {
        //背景
        putDrawable(BACKGROUND_CONTENT, DrawableCreator.createColor(windowBackground));
        putDrawable(BACKGROUND_TEXT_INPUT, DrawableCreator.createShape(dp2px(2), lightWhite));
        putDrawable(BACKGROUND_BAR_NAVIGATION, DrawableCreator.createRoundShape(
                new float[]{0, 0, dp2px(20), dp2px(20)}, colorButtonNormal));
        putDrawable(BACKGROUND_BAR_SEARCH, DrawableCreator.createRoundShape(dp2px(15), colorButtonNormal));
        putDrawable(BACKGROUND_TAB_BAR, DrawableCreator.createRoundShape(dp2px(45), colorForeground));
        putDrawable(BACKGROUND_TAB_ITEM, DrawableCreator.createRoundClickDrawable(
                colorForeground, dp2px(45), colorButtonNormal, dp2px(45)));
        putDrawable(BACKGROUND_PROJECT_TEMPLATE, DrawableCreator.createBorderShape(
                dp2px(2), 1, textColorPrimary));
        putDrawable(BACKGROUND_CIRCLE_PRIMARY, DrawableCreator.createRoundClickDrawable(
                colorPrimaryDark, dp2px(360), colorPrimary, dp2px(360)));

        //按钮
        putDrawable(BUTTON_FLOAT_MENU, DrawableCreator.createRoundBorderShape(
                dp2px(20), colorPrimary, 1, colorForeground));
        putDrawable(BUTTON_PLUGIN_MENU, DrawableCreator.createRoundClickDrawable(
                colorButtonNormal, dp2px(360), colorForeground, dp2px(360)));
        putDrawable(BUTTON_PLUGIN_STATE_ON, DrawableCreator.createRoundShape(dp2px(4), colorPrimary));
        putDrawable(BUTTON_PLUGIN_STATE_OFF, DrawableCreator.createRoundShape(dp2px(4), colorForeground));
        putDrawable(BUTTON_SIDE_BOTTOM, DrawableCreator.createStateDrawable(
                        0, DrawableCreator.createRoundBorderShape(
                                new float[]{8, 0, 0, 0}, colorForeground, 1, colorForeground
                        ),
                        android.R.attr.state_pressed, DrawableCreator.createRoundBorderShape(
                                new float[]{8, 0, 0, 0}, colorButtonNormal, 1, colorForeground
                        )
                )
        );
        putDrawable(BUTTON_SIDE_CENTER, DrawableCreator.createStateDrawable(
                        0, DrawableCreator.createRoundBorderShape(
                                0, colorForeground, 1, colorForeground
                        ),
                        android.R.attr.state_pressed, DrawableCreator.createRoundBorderShape(
                                0, colorButtonNormal, 1, colorForeground
                        )
                )
        );
        putDrawable(BUTTON_SIDE_TOP, DrawableCreator.createStateDrawable(
                        0, DrawableCreator.createRoundBorderShape(
                                new float[]{0, 0, 8, 0}, colorForeground, 1, colorForeground
                        ),
                        android.R.attr.state_pressed, DrawableCreator.createRoundBorderShape(
                                new float[]{0, 0, 8, 0}, colorButtonNormal, 1, colorForeground
                        )
                )
        );
        putDrawable(BUTTON_ICON, DrawableCreator.createRoundRipple(
                        colorButtonNormal, colorForeground, dp2px(30)));

        //前景
        putDrawable(FOREGROUND_CIRCLE_CONTROL_FIND, DrawableCreator.createRoundShape(
                dp2px(6), 0X20F44336)
        );
        putDrawable(FOREGROUND_CIRCLE_CONTROL_FIND_CANCEL, DrawableCreator.createRoundShape(
                dp2px(6), 0)
        );
        putDrawable(FOREGROUND_CIRCLE_CONTROL_SELECTED, DrawableCreator.createRoundShape(
                dp2px(360), 0X20F44336)
        );
        putDrawable(FOREGROUND_CIRCLE_CONTROL_NO_STATE, DrawableCreator.createRoundShape(
                dp2px(360), 0)
        );

        //卡片
        putDrawable(CARD_CLICK, DrawableCreator.createRoundClickDrawable(
                colorButtonNormal, dp2px(15), windowBackground, dp2px(15)));
        putDrawable(CARD_MENU_BACKGROUND, DrawableCreator.createRoundShape(dp2px(6), colorButtonNormal));
        putDrawable(CARD_PLUGIN_ITEM, DrawableCreator.createShape(
                dp2px(6), 1, colorForeground, lightWhiteTouch));
        putDrawable(CARD_RIPPLE, DrawableCreator.createRipple(colorForeground));
        putDrawable(CARD_RIPPLE_NO_RADIUS, DrawableCreator.createRoundRipple(
                colorButtonNormal, colorForeground, 0));
        putDrawable(CARD_RIPPLE_BORDER, DrawableCreator.createRoundBorderRipple(
                colorButtonNormal, colorForeground, 1, colorForeground, colorButtonNormal));
        putDrawable(CARD_RIPPLE_ROUND, DrawableCreator.createRoundRipple(
                colorButtonNormal, colorForeground, dp2px(15)));
        putDrawable(CARD_RIPPLE_TRANSPARENT, DrawableCreator.createRoundBorderRipple(
                transMainColor, transMainTouch, transMainDivider, 1, dp2px(15)));
        putDrawable(CARD_RIPPLE_NO_BOTTOM, DrawableCreator.createRoundRipple(
                colorButtonNormal, colorForeground, new float[]{0, 0, dp2px(15), dp2px(15)}));
        putDrawable(CARD_RIPPLE_NO_BOTTOM_SMALL, DrawableCreator.createRoundRipple(
                colorButtonNormal, colorForeground, new float[]{0, 0, dp2px(3), dp2px(3)}));
        putDrawable(CARD_RIPPLE_NO_LEFT, DrawableCreator.createRoundClickDrawable(
                        colorForeground, new float[]{0, 15, 0, 15},
                        colorButtonNormal, new float[]{0, 15, 0, 15}
                )
        );
        putDrawable(CARD_RIPPLE_NO_RIGHT, DrawableCreator.createRoundClickDrawable(
                        colorForeground, new float[]{15, 0, 15, 0},
                        colorButtonNormal, new float[]{15, 0, 15, 0}
                )
        );
        putDrawable(CARD_RIPPLE_NO_TOP_SMALL, DrawableCreator.createRoundRipple(
                colorButtonNormal, colorForeground, new float[]{3, 3, 0, 0}));

        //其他
        putDrawable(EDITOR_CURSOR, DrawableCreator.createShape(
                dp2px(2), lightWhite)
        );
    }

    private int dp2px(int dp) {
        return DensityUtils.dipToPx(getApplicationContext(), dp);
    }*/
}