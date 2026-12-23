package com.qiplat.develop.page.module.file;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.qiplat.develop.R;
import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.util.file.FileUtils;

import org.json.JSONArray;
import org.json.JSONException;

/**
 * 文件标记适配器
 * @author Scave
 */
public class FileMarksAdapter extends BaseAdapter {

    private final Context context;
    private final JSONArray files;

    public FileMarksAdapter(Context context, JSONArray files) {
        this.context = context;
        this.files = files;
    }

    @Override
    public int getCount() {
        return files.length();
    }

    @Override
    public Object getItem(int position) {
        try {
            return files.get(position);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_file_marks_sheet, null);
            holder = new ViewHolder();
            holder.titleView = convertView.findViewById(R.id.file_marks_title);
            holder.pathView = convertView.findViewById(R.id.file_marks_path);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        try {
            String path = files.getString(position);
            String name = FileUtils.getFileName(path);
            holder.titleView.setText(name);
            holder.pathView.setText(path);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return convertView;
    }

    static class ViewHolder {
        QiTextView titleView;
        QiTextView pathView;
    }
}
