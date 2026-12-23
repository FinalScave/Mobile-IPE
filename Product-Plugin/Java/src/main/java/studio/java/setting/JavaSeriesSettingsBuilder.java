package studio.java.setting;

import android.content.Context;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.api.component.widget.item.ISettingGroupView;
import com.rapid.api.component.widget.item.ITextArrowItemView;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.framework.common.setting.AsSubSettingsInfo;
import com.rapid.api.framework.common.setting.BaseSettingsBuilder;
import com.qiplat.open.ui.widget.input.QiTextInputField;
import com.rapid.framework.data.SharedPreferences;

import studio.java.R;
import studio.java.android.page.key.CreateKeyPage;
import studio.java.android.page.key.KeyInfoDialog;
import studio.java.base.lang.java.JavaOperatorProvider;
import studio.java.base.util.ContextLocal;

public class JavaSeriesSettingsBuilder extends BaseSettingsBuilder {
    /**
     * 是否启用V2/V3签名
     */
    public final static String V2SIGN_ENABLED = "ANDROID_V2SIGN_ENABLED";
    /**
     * 签名证书路径
     */
    public final static String KEY_PATH = "ANDROID_KEY_PATH";
    /**
     * 签名证书配置
     */
    public final static String KEY = "ANDROID_KEY";
    /**
     * SDK配置信息
     */
    public final static String SDK_CONFIG = "STD_ANDROID_SDK_CONFIG";
    public final static String OPERATORS = "JAVA_OPERATORS";

    private ISettingGroupView compileView;
    private ISettingGroupView signView;
    private ISettingGroupView otherView;
    private ITextArrowItemView keyView;
    private ITextArrowItemView opView;
    private final static int CERT_CODE = 2333;

    private void showOperatorDialog(String operators) {
        Context resContext = ContextLocal.currentContext();
        QiTextInputField view = new QiTextInputField(getActivity());
        view.setTitle(resContext.getString(R.string.dialog_operators_input_title));
        view.setText(operators);
        QiBottomDialog dialog = QiBottomDialog.make(getActivity());
        dialog.setTitle(resContext.getString(R.string.dialog_operators_input_title));
        dialog.setContentView(view);
        dialog.setPositiveButton(
                resContext.getString(R.string.dialog_operators_input_confirm),
                v -> {
                    String text = view.getText();
                    opView.setDescription(text);
                    SharedPreferences sharedPreferences = Platform.getSharedPreferences();
                    sharedPreferences.putString(OPERATORS, text);
                    sharedPreferences.commit();
                    dialog.dismiss();
                }
        );
        dialog.show();
    }

    @Override
    public String getParentId() {
        return ID_ROOT;
    }

    @Override
    public String getId() {
        return "Java";
    }

    @Override
    public AsSubSettingsInfo getAsSubSettingsInfo() {
        return new AsSubSettingsInfo(
                "项目管理器",
                "Java项目管理器",
                "Java项目管理器相关设置"
        );
    }

    @Override
    public void build(SettingsPage page) {
        SharedPreferences sharedPreferences = Platform.getSharedPreferences();
        Context context = ContextLocal.currentContext();
        compileView = page.getOrAddSettingGroup(context.getString(R.string.setting_category_compilation));
        signView = page.getOrAddSettingGroup(context.getString(R.string.setting_category_signing));
        otherView = page.getOrAddSettingGroup(context.getString(R.string.setting_category_others));
        compileView.addSwitchItem(
                context.getString(R.string.setting_compilation_sign_v2),
                context.getString(R.string.setting_compilation_sign_v2_desc),
                V2SIGN_ENABLED,
                sharedPreferences.getBoolean(V2SIGN_ENABLED, false)
        );
        signView.addArrowItem(
                context.getString(R.string.setting_signing_key_create),
                context.getString(R.string.setting_signing_key_create_desc),
                "",
                view -> page.startPluginPage(CreateKeyPage.class)
        );
        String path = sharedPreferences.getString(KEY_PATH);
        keyView = signView.addArrowItem(
                context.getString(R.string.setting_signing_key_current),
                (path == null ? "AndroidDebug" : path),
                "",
                v -> openFileSelector(FileSuffixes.CERTS, this::handleFileCallback)
        );
        String operators = sharedPreferences.getString(OPERATORS);
        if (operators == null) {
            operators = new String(JavaOperatorProvider.JAVA_OPERATORS);
        }
        String finalOperators = operators;
        opView = otherView.addArrowItem(
                context.getString(R.string.setting_others_operator),
                operators,
                "",
                v -> showOperatorDialog(finalOperators)
        );
    }

    private void handleFileCallback(String path) {
        if (path != null) {
            keyView.setDescription(path);
            Context context = ContextLocal.currentContext();
            KeyInfoDialog dialog = new KeyInfoDialog(context, path);
            dialog.setTitle(R.string.dialog_key_input_title);
            dialog.setCancelable(true);
            dialog.show();
        }
    }

    @Override
    public void dispose() {
        compileView = null;
        signView = null;
        otherView = null;
        keyView = null;
        opView = null;
    }
}
