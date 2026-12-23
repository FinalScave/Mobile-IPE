package studio.java.android.page.key;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.qiplat.open.ui.module.button.QiButton;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.android.ui.widget.input.RapidFormView;
import com.rapid.api.Platform;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.OptionFormInput;

import org.json.JSONObject;

import studio.java.setting.JavaSeriesSettingsBuilder;

public class KeyInfoDialog extends QiBottomDialog {
    private final String[] keyTypes = {"JKS", "PKCS12", "X509"};
    private final Form form = new Form();
    private RapidFormView inputArea;
    private String keyPath = null;

    public KeyInfoDialog(@NonNull Context context) {
        super(context);
    }

    public KeyInfoDialog(@NonNull Context context, String keyPath) {
        super(context);
        this.keyPath = keyPath;
        initDialog(context);
    }

    private void initDialog(Context context) {
        QiLinearLayout root = new QiLinearLayout(context);
        root.setOrientation(LinearLayoutCompat.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        this.inputArea = new RapidFormView(context);
        OptionFormInput typeOptionMessage = new OptionFormInput(
                Keys.TYPE, "证书类型",
                "签名证书的类型",
                new FormInput[]{
                        new FormInput(
                                FormInput.Kind.INTEGER, "JKS",
                                "JKS", "JKS", 0
                        ),
                        new FormInput(
                                FormInput.Kind.INTEGER, "PKCS12",
                                "PKCS12", "PKCS12", 1
                        ),
                        new FormInput(
                                FormInput.Kind.INTEGER, "X509",
                                "X509", "X509", 2
                        )
                });
        typeOptionMessage.setUserOption(typeOptionMessage.getOptions()[0]);
        form.addInput(typeOptionMessage);
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.PATH,
                "证书路径", "签名证书的本地路径",
                keyPath == null ? null : keyPath
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.ALIAS,
                "证书别名/X509证书路径", "签名证书的名称/X509证书路径", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.STORE_PASS,
                "证书储存密码", "签名证书的储存密码", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.PASS,
                "证书密码", "签名证书的密码", ""
        ));
        inputArea.setForm(form);
        root.addView(inputArea);
        QiButton submit = new QiButton(context);
        submit.setLayoutParams(new LinearLayoutCompat.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        submit.setText("提交");
        root.addView(submit);
        submit.setOnClickListener(v -> {
            submitKeyInfo();
        });
        setContentView(root);
    }

    private void submitKeyInfo() {
        try {
            this.inputArea.collectUserInput(null);
            int type = ((OptionFormInput) form.getInput(Keys.TYPE))
                    .getUserOption().getIntValue();
            String path = form.getInput(Keys.PATH).getStringValue();
            String alias = form.getInput(Keys.ALIAS).getStringValue();
            String storePass = form.getInput(Keys.STORE_PASS).getStringValue();
            String pass = form.getInput(Keys.PASS).getStringValue();
            if ("".equals(path) || "".equals(alias)) {
                Toast.makeText(getContext(), "信息填写不完整", Toast.LENGTH_SHORT).show();
                return;
            }
            JSONObject object = new JSONObject();
            object.put(Keys.TYPE, type);
            object.put(Keys.ALIAS, alias);
            object.put(Keys.PATH, path);
            object.put(Keys.STORE_PASS, storePass);
            object.put(Keys.PASS, pass);
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            sharedPreferences.putJSONObject(JavaSeriesSettingsBuilder.KEY, object);
            sharedPreferences.putString(JavaSeriesSettingsBuilder.KEY_PATH, path);
            sharedPreferences.commit();
            dismiss();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class Keys {
        public static final String TYPE = "type";
        public static final String ALIAS = "alias";
        public static final String PATH = "path";
        public static final String STORE_PASS = "storePass";
        public static final String PASS = "pass";
    }
}
