package studio.java.android.page.key;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.android.ui.app.RapidPluginPage;
import com.qiplat.open.ui.module.button.QiButton;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.rapid.android.ui.widget.input.RapidFormView;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.OptionFormInput;
import com.rapid.api.project.toolchain.android.signer.KeyGenParams;
import com.qiplat.open.ui.util.DensityUtils;

import java.io.File;

import studio.java.R;

public class CreateKeyPage extends RapidPluginPage {
    private RapidFormView inputArea;
    private final Form form = new Form();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        QiLinearLayout root = new QiLinearLayout(getActivity());
        root.setOrientation(QiLinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        inputArea = new RapidFormView(getActivity());
        LinearLayoutCompat.LayoutParams inputParams = new LinearLayoutCompat.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputParams.weight = 1;
        OptionFormInput typeOptionMessage = getOptionFormInput();
        form.addInput(typeOptionMessage);
        String keyPath = getSystemPath().getPublicPath(PublicPath.KEYS);
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.STORE_PATH,
                "储存路径", "如:" + keyPath + File.separator + "xxx.jks", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.KEY_ALIAS,
                "证书别名/X509证书路径", "签名证书的名称/X509证书路径", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.STORE_PASS,
                "证书储存密码", "签名证书的储存密码(读取证书时需要)", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.KEY_PASS,
                "证书密码", "签名证书的密码", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.INTEGER, Keys.VALIDITY,
                "证书有效期", "签名证书的有效期(单位:年,需小于等于100)", 5
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.COMMON_NAME,
                "名字或姓氏", "如:Li hua/Tom", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.ORG_UNIT,
                "组织单位", "企业/工作室/机构名称", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.ORG_NAME,
                "组织名称", "组织单位部门/子机构名称", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.LOCALITY_NAME,
                "城市/区域", "如:Beijing/Shanghai/Chengdu", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.STATE_NAME,
                "省/自治区", "如:Sichuan/Xinjiang", ""
        ));
        form.addInput(new FormInput(
                FormInput.Kind.STRING, Keys.COUNTRY_NAME,
                "国家代码", "如:CN/USA/UK", "CN"
        ));
        inputArea.setForm(form);
        root.addView(inputArea, inputParams);
        //创建按钮
        QiButton createButton = new QiButton(getActivity());
        createButton.setText("创建");
        createButton.setTextSize(15f);
        createButton.setBackgroundResource(R.drawable.btn_primary);
        LinearLayoutCompat.LayoutParams buttonParams = new LinearLayoutCompat.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                DensityUtils.dipToPx(getActivity(), 40)
        );
        buttonParams.leftMargin = DensityUtils.dipToPx(getActivity(), 20);
        buttonParams.rightMargin = buttonParams.leftMargin;
        buttonParams.bottomMargin = DensityUtils.dipToPx(getActivity(), 5);
        buttonParams.topMargin = buttonParams.bottomMargin;
        root.addView(createButton, buttonParams);
        createButton.setOnClickListener(v -> {
            inputArea.collectUserInput(null);
            createCertificate(this.form);
        });
        this.initialize(root, "创建证书");
    }

    @NonNull
    private static OptionFormInput getOptionFormInput() {
        OptionFormInput typeOptionMessage = new OptionFormInput(
                Keys.TYPE, "证书类型",
                "签名证书的类型",
                new FormInput[]{
                        new FormInput(
                                FormInput.Kind.INTEGER, "JKS",
                                "JKS", "JKS", KeyType.JKS
                        ),
                        new FormInput(
                                FormInput.Kind.INTEGER, "PKCS12",
                                "PKCS12", "PKCS12", KeyType.PKCS12
                        ),
                        new FormInput(
                                FormInput.Kind.INTEGER, "X509",
                                "X509", "X509", KeyType.X509
                        )
                });
        typeOptionMessage.setUserOption(typeOptionMessage.getOptions()[0]);
        return typeOptionMessage;
    }

    private void createCertificate(Form form) {
        int years = form.getInput(Keys.VALIDITY).getIntValue();
        KeyGenParams params = new KeyGenParams();
        params.storePath = form.getInput(Keys.STORE_PATH).getStringValue();
        params.keyAlias = form.getInput(Keys.KEY_ALIAS).getStringValue();
        params.storePassword = form.getInput(Keys.STORE_PASS).getStringValue().toCharArray();
        params.keyPassword = form.getInput(Keys.KEY_PASS).getStringValue().toCharArray();
        params.commonName = form.getInput(Keys.COMMON_NAME).getStringValue();
        params.organizationUnit = form.getInput(Keys.ORG_UNIT).getStringValue();
        params.organizationName = form.getInput(Keys.ORG_NAME).getStringValue();
        params.localityName = form.getInput(Keys.LOCALITY_NAME).getStringValue();
        params.stateName = form.getInput(Keys.STATE_NAME).getStringValue();
        params.country = form.getInput(Keys.COUNTRY_NAME).getStringValue();
        params.type = (KeyType) ((OptionFormInput) form.getInput(Keys.TYPE)).getUserOption().getValue();
        if ("".equals(params.storePath) || "".equals(params.keyAlias) || 0 == years) {
            Toast.makeText(getActivity(), "信息未填写完整", Toast.LENGTH_SHORT).show();
            return;
        }
        params.days = years * 365L;
        try {
            getService(ProjectServiceKeys.TOOLCHAIN).getTool(Tool.APK_SIGNER).generateKey(params);
            Toast.makeText(getActivity(), "创建成功", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    public static class Keys {
        public static final String TYPE = "type";
        public static final String STORE_PATH = "storePath";
        public static final String KEY_ALIAS = "keyAlias";
        public static final String STORE_PASS = "storePassword";
        public static final String KEY_PASS = "keyPassword";
        public static final String DAYS = "days";
        public static final String VALIDITY = "validity";
        public static final String COMMON_NAME = "commonName";
        public static final String LOCALITY_NAME = "localityName";
        public static final String ORG_NAME = "organizationName";
        public static final String ORG_UNIT = "organizationUnit";
        public static final String STATE_NAME = "stateName";
        public static final String COUNTRY_NAME = "country";
    }
}
