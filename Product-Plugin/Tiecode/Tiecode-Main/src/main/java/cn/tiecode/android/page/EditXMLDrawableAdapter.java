package cn.tiecode.android.page;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.qiplat.open.ui.module.text.QiTextView;

import java.util.List;

import cn.tiecode.R;
import cn.tiecode.api.android.style.graphics.Item;
import cn.tiecode.api.android.style.graphics.ItemStateTranslator;

public class EditXMLDrawableAdapter extends BaseAdapter {

    private final Context context;
    private final List<Item> items;
    private OnEditListener editListener;
    private OnDeleteListener deleteListener;

    public EditXMLDrawableAdapter(Context context, List<Item> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @SuppressLint("InflateParams")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_drawable_make_state, null);
            holder = new ViewHolder();
            holder.titleView = convertView.findViewById(R.id.xml_drawable_state_title);
            holder.editView = convertView.findViewById(R.id.xml_drawbale_state_edit);
            holder.deleteView = convertView.findViewById(R.id.xml_drawbale_state_delete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.titleView.setText(getStateTitle(items.get(position)));
        holder.editView.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.edit(items.get(position));
            }
        });
        holder.deleteView.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.delete(items.get(position));
            }
            items.remove(position);
            notifyDataSetChanged();
        });
        return convertView;
    }

    private String getStateTitle(Item item) {
        String result = "";
        List<Item.State> states = item.states;
        for (int i = 0, size = states.size(); i < size; i++) {
            Item.State state = states.get(i);
            if (i > 0) {
                result += "\n";
            }
            result += ItemStateTranslator.xmlName2ChineseName(state.name, state.value);
        }
        return result;
    }

    public void setOnEditListener(OnEditListener editListener) {
        this.editListener = editListener;
    }

    public void setOnDeleteListener(OnDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public interface OnEditListener {
        void edit(Item item);
    }

    public interface OnDeleteListener {
        void delete(Item item);
    }

    static class ViewHolder {
        QiTextView titleView;
        QiTextView editView;
        QiTextView deleteView;
    }
}
