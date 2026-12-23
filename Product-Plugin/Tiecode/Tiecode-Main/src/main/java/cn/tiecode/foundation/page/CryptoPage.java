package cn.tiecode.foundation.page;

import static cn.tiecode.foundation.page.adapter.CryptoModesAdapter.POSITION_DECRYPT;
import static cn.tiecode.foundation.page.adapter.CryptoModesAdapter.POSITION_ENCRYPT;
import static cn.tiecode.foundation.page.adapter.CryptoParamsAdapter.POSITION_CONTENT;
import static cn.tiecode.foundation.page.adapter.CryptoParamsAdapter.POSITION_KEY;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog;
import com.rapid.android.ui.app.RapidPluginPage;
import com.qiplat.open.ui.module.layout.tab.QiTabLayout;
import com.qiplat.open.ui.module.spinner.QiSpinner;
import com.qiplat.open.ui.module.viewpager.QiViewPager;
import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.rapid.api.Platform;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.framework.BackgroundTask;
import com.rapid.util.crypto.RSAKeyPair;

import cn.tiecode.R;
import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.provider.CryptoService;
import cn.tiecode.foundation.page.adapter.CryptoModesAdapter;

/**
 * 加密解密页面
 *
 * @author ChaoYuan
 */
public class CryptoPage extends RapidPluginPage {
    private final static int DROP_DOWN_HEIGHT_DP = 300;
    private QiSpinner spinner;
    private ArrayAdapter<String> spinnerAdapter;
    private QiTabLayout tabLayout;
    private QiViewPager viewpager;
    private CryptoModesAdapter viewpagerAdapter;
    private CryptoService cryptoProvider;
    private String algorithmName;

    /**
     * 子界面组件
     */
    private QiTabLayout encryptItemTabLayout;
    private QiViewPager encryptItemViewPager;
    private QiTabLayout decryptItemTabLayout;
    private QiViewPager decryptItemViewPager;
    private QiCodeEditor encryptContentEditor;
    private QiCodeEditor encryptKeyEditor;
    private QiCodeEditor decryptContentEditor;
    private QiCodeEditor decryptKeyEditor;

    @SuppressLint("InflateParams")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        View rootView = LayoutInflater.from(getActivity()).inflate(R.layout.fragment_crypto, null);
        initialize(rootView, "加密解密");
        initViews(rootView);
    }

    private void initViews(View rootView) {
        this.spinner = rootView.findViewById(R.id.crypto_spinner);
        this.tabLayout = rootView.findViewById(R.id.crypto_tab_layout);
        this.viewpager = rootView.findViewById(R.id.crypto_viewpager);

        /*
          算法列表组件
         */
        this.cryptoProvider = Platform.getService(TiecodeApiKeys.PROVIDER_CRYPTO);
        String[] names = cryptoProvider.getAlgorithmNames();
        this.spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        spinner.setAdapter(spinnerAdapter);
        spinner.setDropDownHeight(dp2px(DROP_DOWN_HEIGHT_DP));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                algorithmName = names[position];
                switch (algorithmName) {
                    case "RSA":
                        genRsaKeyPair();
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        /*
          分页列表组件
         */
        viewpagerAdapter = new CryptoModesAdapter(this);
        viewpager.setAdapter(viewpagerAdapter);
        viewpager.setScrollEnabled(false);
        tabLayout.addOnTabSelectedListener(new TabLayout.ViewPagerOnTabSelectedListener(viewpager));

        initViewStyles();
    }

    /**
     * 生成RSA密钥对
     */
    public void genRsaKeyPair() {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(getActivity());
        dialog.setTitle("是否生成RSA密钥对");
        dialog.setInputTitle("请输入密钥对长度(建议1024位以上)");
        dialog.setInputHint("密钥对长度(最低256位)");
        dialog.setText("2048");
        dialog.setPositiveButton("生成", v -> {
            QiLoadingDialog loadingDialog = QiLoadingDialog.make(getActivity());
            loadingDialog.setTitle("生成中");
            loadingDialog.setCancelable(false);
            loadingDialog.setTipText("正在生成，请稍后...");
            BackgroundTask.getInstance().execute(() -> {
                try {
                    RSAKeyPair keyPair = new RSAKeyPair(Integer.parseInt(dialog.getText().trim()));
                    runUi(() -> {
                        encryptKeyEditor.setText(keyPair.getPublicKey());
                        decryptKeyEditor.setText(keyPair.getPrivateKey());
                        openEncryptKeyPage();
                        openDecryptKeyPage();
                        toast("已生成");
                        loadingDialog.dismiss();
                    });
                } catch (Exception e) {
                    toast("生成失败");
                    loadingDialog.dismiss();
                }
            });
            dialog.dismiss();
        });
    }

    private void initViewStyles() {
        int colorPrimary = getAppThemeService().getTheme().getColor(AppTheme.COLOR_PRIMARY);
        if (colorPrimary != 0) {
            spinner.setBackgroundTintList(ColorStateList.valueOf(colorPrimary));
        }
    }

    /**
     * 执行加密
     */
    public void performEncrypt() {
        String content = encryptContentEditor.getText().toString();
        String key = encryptKeyEditor.getText().toString();

        QiLoadingDialog dialog = QiLoadingDialog.make(getActivity());
        dialog.setTitle("加密中");
        dialog.setCancelable(false);
        dialog.setTipText("正在加密，请稍后...");
        BackgroundTask.getInstance().execute(() -> {
            String result;
            try {
                result = cryptoProvider.encrypt(algorithmName, content, key);
            } catch (Exception e) {
                toast(e);
                dialog.dismiss();
                return;
            }

            runUi(() -> {
                if (result != null) {
                    decryptContentEditor.setText(result);
                    openDecryptPage();
                } else {
                    toast("加密失败");
                }
                dialog.dismiss();
            });
        });
    }

    /**
     * 执行解密
     */
    public void performDecrypt() {
        String content = decryptContentEditor.getText().toString();
        String key = decryptKeyEditor.getText().toString();

        QiLoadingDialog dialog = QiLoadingDialog.make(getActivity());
        dialog.setTitle("解密中");
        dialog.setCancelable(false);
        dialog.setTipText("正在解密，请稍后...");
        BackgroundTask.getInstance().execute(() -> {
            String result;
            try {
                result = cryptoProvider.decrypt(algorithmName, content, key);
            } catch (Exception e) {
                toast(e);
                dialog.dismiss();
                return;
            }

            runUi(() -> {
                if (result != null) {
                    encryptContentEditor.setText(result);
                    openEncryptPage();
                } else {
                    toast("解密失败");
                }
                dialog.dismiss();
            });
        });
    }

    private void runUi(Runnable runnable) {
        if (Thread.currentThread() == getMainLooper().getThread()) {
            runnable.run();
        } else {
            runOnUiThread(runnable);
        }
    }

    private void toast(Object text) {
        runUi(() -> {
            Toast.makeText(getActivity(), String.valueOf(text), Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * 打开加密密钥页面
     */
    public void openEncryptKeyPage() {
        encryptItemTabLayout.selectTab(encryptItemTabLayout.getTabAt(POSITION_KEY));
        encryptItemViewPager.setCurrentItem(POSITION_KEY);
    }

    /**
     * 打开解密密钥页面
     */
    public void openDecryptKeyPage() {
        decryptItemTabLayout.selectTab(decryptItemTabLayout.getTabAt(POSITION_KEY));
        decryptItemViewPager.setCurrentItem(POSITION_KEY);
    }

    /**
     * 打开加密界面
     */
    public void openEncryptPage() {
        tabLayout.selectTab(tabLayout.getTabAt(POSITION_ENCRYPT));
        viewpager.setCurrentItem(POSITION_ENCRYPT);
        encryptItemTabLayout.selectTab(encryptItemTabLayout.getTabAt(POSITION_CONTENT));
        encryptItemViewPager.setCurrentItem(POSITION_CONTENT);
    }

    /**
     * 打开解密界面
     */
    public void openDecryptPage() {
        tabLayout.selectTab(tabLayout.getTabAt(POSITION_DECRYPT));
        viewpager.setCurrentItem(POSITION_DECRYPT);
        decryptItemTabLayout.selectTab(decryptItemTabLayout.getTabAt(POSITION_CONTENT));
        decryptItemViewPager.setCurrentItem(POSITION_CONTENT);
    }

    public void setEncryptItemTabLayout(QiTabLayout tabLayout) {
        encryptItemTabLayout = tabLayout;
    }

    public void setEncryptItemViewPager(QiViewPager viewpager) {
        encryptItemViewPager = viewpager;
    }

    public void setDecryptItemTabLayout(QiTabLayout tabLayout) {
        decryptItemTabLayout = tabLayout;
    }

    public void setDecryptItemViewPager(QiViewPager viewpager) {
        decryptItemViewPager = viewpager;
    }

    public void setEncryptContentEditor(QiCodeEditor editor) {
        encryptContentEditor = editor;
    }

    public void setEncryptKeyEditor(QiCodeEditor editor) {
        encryptKeyEditor = editor;
    }

    public void setDecryptContentEditor(QiCodeEditor editor) {
        decryptContentEditor = editor;
    }

    public void setDecryptKeyEditor(QiCodeEditor editor) {
        decryptKeyEditor = editor;
    }

    private int dp2px(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
