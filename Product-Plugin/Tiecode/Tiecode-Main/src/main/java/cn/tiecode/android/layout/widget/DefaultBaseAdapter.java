package cn.tiecode.android.layout.widget;

import android.content.Context;
import android.widget.ArrayAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认的项目适配器
 * @author Scave
 */
public class DefaultBaseAdapter extends ArrayAdapter<String> {
    private final static List<String> items;

    static {
        items = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            items.add("项目" + i);
        }
    }

    public DefaultBaseAdapter(Context context) {
        super(context, android.R.layout.simple_list_item_1, items);
    }
}
