package com.tiecode.setting;

import android.view.View;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.api.component.widget.item.ISettingGroupView;
import com.rapid.api.framework.common.setting.AsSubSettingsInfo;
import com.rapid.api.framework.common.setting.BaseSettingsBuilder;
import com.rapid.util.file.FileUtils;
import com.tiecode.setting.TiecodeSettingsBuilder;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import cn.tiecode.api.PublicPathExt;

/**
 * @author wystudio
 */
public class TlbSettingBuilder extends BaseSettingsBuilder {
    public final static String ID = "TiecodeTlb";
    private final String TlbPath = getSystemPath().getPublicPath(PublicPathExt.LIBS) + "/Tiecode/Android/";
    private ISettingGroupView tlbListGroup = null;
    private File tlbListFile;

    private final String KEY_TLB_INFO_NAME = "name";
    private final String KEY_TLB_INFO_DESCRIPTION = "description";
    private final String KEY_TLB_INFO_AUTHOR = "author";
    private final String KEY_TLB_INFO_CONTACT = "contact";
    private final String KEY_TLB_INFO_VERSION = "version";

    @Override
    public void build(SettingsPage page) {
        tlbListGroup = page.getOrAddSettingGroup("绳包列表");
        tlbListFile = new File(TlbPath);
        updataTlbListItem();
    }

    private void updataTlbListItem(){
        tlbListGroup.removeAllItem();
        for (File file : tlbListFile.listFiles()) {
            if (file.isDirectory()){
                try {
                    addTlbItem(file);
                } catch (Throwable ignore) {}
            }
        }
    }

    private void addTlbItem(File file){
        String name = getTlbInfo(file,KEY_TLB_INFO_NAME);
        String description = getTlbInfo(file,KEY_TLB_INFO_DESCRIPTION);
        tlbListGroup.addArrowItem(name, description, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                QiBottomDialog dialog = new QiBottomDialog(getActivity());
                String builder = name + "\n" +
                        "描述：" + description + "\n" +
                        "作者：" + getTlbInfo(file, KEY_TLB_INFO_AUTHOR) + "\n" +
                        "联系方式：" + getTlbInfo(file, KEY_TLB_INFO_CONTACT) + "\n" +
                        "版本：" + getTlbInfo(file, KEY_TLB_INFO_VERSION) + "\n";
                dialog.setContent(builder);
                dialog.setPositiveButton("删除绳包", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (name.equals("安卓基本库")){
                            showToastTips("基本库不支持删除");
                            return;
                        }

                        FileUtils.delete(file);
                        showToastTips("删除成功");
                        runUI(new Runnable() {
                            @Override
                            public void run() {
                                dialog.dismiss();
                                updataTlbListItem();
                            }
                        });
                    }
                });
            }
        });
    }

    private String getTlbInfo(File tlbFile,String KEY){
        File tlbJsonFile = new File(tlbFile,"lib.json");
        try {
            JSONObject json = new JSONObject(FileUtils.readFile(tlbJsonFile));
            return json.optString(KEY,"未知");
        } catch (JSONException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void showToastTips(String text){
        runUI(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(getActivity(), text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public String getParentId() {
        return TiecodeSettingsBuilder.ID;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public AsSubSettingsInfo getAsSubSettingsInfo() {
        return new AsSubSettingsInfo("绳包配置","绳包管理","可查看绳包信息以及删除绳包等");
    }

    @Override
    public void dispose() {

    }
}
