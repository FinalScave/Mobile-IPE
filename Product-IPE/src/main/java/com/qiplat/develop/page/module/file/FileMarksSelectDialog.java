package com.qiplat.develop.page.module.file;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.develop.R;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.framework.common.setting.AppSettingKeys;
import com.rapid.framework.data.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;

/**
 * 文件收藏选择Sheet
 *
 * @author Scave
 */
public class FileMarksSelectDialog extends QiBottomDialog {

    private FileMarksAdapter adapter;
    private JSONArray files;
    private OnDirectorySelectListener listener;

    public FileMarksSelectDialog(Context context, JSONArray files) {
        super(context);
        this.files = files;
        initDialog(context);
    }

    public void initDialog(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_file_marks, null);
        setContentView(view);
        ListView listView = view.findViewById(R.id.file_marks_list);
        adapter = new FileMarksAdapter(context, files);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (listener != null) {
                    try {
                        listener.onSelect(new File(files.getString(position)));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                try {
                    String path = files.getString(position);
                    showRemoveDialog(path);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return true;
            }
        });
    }

    private void showRemoveDialog(String path) {
        QiBottomDialog dialog = QiBottomDialog.make(getContext());
        dialog.setTitle(R.string.text_tip)
                .setContent(getContext().getString(R.string.dialog_content_unmark, path))
                .setPositiveButton(R.string.text_ok, v -> {
                    SharedPreferences sharedPreferences = Platform.getSharedPreferences();
                    try {
                        for (int i = 0; i < files.length(); i++) {
                            if (files.get(i).equals(path)) {
                                files.remove(i);
                                adapter.notifyDataSetChanged();
                                sharedPreferences.putJSONArray(AppSettingKeys.FILE_MARKED_DIRS, files);
                                sharedPreferences.commit();
                                break;
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    dialog.dismiss();
                }).show();
    }

    public void setOnDirectorySelectListener(OnDirectorySelectListener listener) {
        this.listener = listener;
    }

    public interface OnDirectorySelectListener {
        void onSelect(File dir);
    }
}
