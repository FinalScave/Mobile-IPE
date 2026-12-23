package cn.tiecode.foundation.page.adapter;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.google.android.material.tabs.TabLayout;
import com.qiplat.open.ui.module.layout.tab.QiTabLayout;
import com.qiplat.open.ui.module.button.QiButton;
import com.qiplat.open.ui.module.viewpager.QiViewPager;

import cn.tiecode.R;
import cn.tiecode.foundation.page.CryptoPage;

public class CryptoModesAdapter extends PagerAdapter {
    public final static int POSITION_ENCRYPT = 0; // 加密界面索引
    public final static int POSITION_DECRYPT = 1; // 解密界面索引
    public final static int MODE_COUNT = 2;
    private final CryptoPage page;

    public CryptoModesAdapter(CryptoPage page) {
        this.page = page;
    }

    @Override
    public int getCount() {
        return MODE_COUNT;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @SuppressLint("InflateParams")
    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        View rootView = View.inflate(page.getActivity(), R.layout.item_crypto_mode, null);
        initViews(rootView, position);
        container.addView(rootView);
        return rootView;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeViewAt(position);
    }

    private void initViews(View rootView, int position) {
        QiTabLayout tabLayout = rootView.findViewById(R.id.crypto_item_tab_layout);
        QiViewPager viewpager = rootView.findViewById(R.id.crypto_item_viewpager);
        QiButton button = rootView.findViewById(R.id.crypto_item_button);

        /*
          算法列表组件
         */
        CryptoParamsAdapter adapter = new CryptoParamsAdapter(page, position);
        viewpager.setAdapter(adapter);
        viewpager.setScrollEnabled(false);
        tabLayout.addOnTabSelectedListener(new TabLayout.ViewPagerOnTabSelectedListener(viewpager));

        switch (position) {
            case POSITION_ENCRYPT:
                page.setEncryptItemTabLayout(tabLayout);
                page.setEncryptItemViewPager(viewpager);
                button.setText("加密");
                button.setOnClickListener((v) -> {
                    page.performEncrypt();
                });
                break;
            case POSITION_DECRYPT:
                page.setDecryptItemTabLayout(tabLayout);
                page.setDecryptItemViewPager(viewpager);
                button.setText("解密");
                button.setOnClickListener((v) -> {
                    page.performDecrypt();
                });
                break;
        }
    }
}
