package cn.tiecode.android.page;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomCheckListDialog;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.android.ui.app.RapidPluginPage;
import com.qiplat.open.ui.module.button.QiButton;
import com.qiplat.open.ui.widget.input.QiProgressInputField;
import com.qiplat.open.ui.widget.input.QiSelectionInputField;
import com.qiplat.open.ui.widget.input.QiTextInputField;
import com.rapid.android.ui.widget.dialog.ColorPickerDialog;
import com.rapid.api.Platform;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import cn.tiecode.R;
import cn.tiecode.api.android.style.StyleApplicatorImpl;
import cn.tiecode.api.android.style.graphics.Corners;
import cn.tiecode.api.android.style.graphics.Item;
import cn.tiecode.api.android.style.graphics.ItemStateTranslator;
import cn.tiecode.api.android.style.graphics.Selector;
import cn.tiecode.api.android.style.graphics.SerializeUtils;
import cn.tiecode.api.android.style.graphics.Shape;
import cn.tiecode.api.android.style.graphics.Solid;
import cn.tiecode.api.android.style.graphics.Stroke;
import cn.tiecode.api.android.style.graphics.StyleNode;
import cn.tiecode.foundation.project.TiecodeProject;

/**
 * XML背景图编辑页面
 *
 * @author Scave
 */
public class EditXMLDrawablePage extends RapidPluginPage {
    private View styleOutput;
    private ListView stateList;
    private QiButton addStateButton;
    private QiTextInputField fileNameInput;
    private QiButton generateButton;
    private List<Item> items;
    private EditXMLDrawableAdapter adapter;
    private StyleNode node;

    @SuppressLint("InflateParams")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        View rootView = LayoutInflater.from(getActivity()).inflate(R.layout.fragment_make_xml_drawable, null);
        initialize(rootView, "XML背景图制作");
        initViews(rootView);
    }

    private void initViews(View rootView) {
        //初始化变量
        this.items = new ArrayList<>();
        this.styleOutput = rootView.findViewById(R.id.xml_drawable_preview);
        this.stateList = rootView.findViewById(R.id.xml_drawable_state_list);
        this.addStateButton = rootView.findViewById(R.id.make_xml_add_state);
        this.fileNameInput = rootView.findViewById(R.id.make_xml_file_name);
        this.generateButton = rootView.findViewById(R.id.make_xml_generate);

        //设置适配器
        this.adapter = new EditXMLDrawableAdapter(getActivity(), items);
        stateList.setAdapter(adapter);

        //设置事件
        adapter.setOnEditListener(new EditXMLDrawableAdapter.OnEditListener() {
            @Override
            public void edit(Item item) {
                changeShape(item);
            }
        });
        adapter.setOnDeleteListener(new EditXMLDrawableAdapter.OnDeleteListener() {
            @Override
            public void delete(Item item) {
                applyShape();
            }
        });
        addStateButton.setOnClickListener(v -> {
            Item item = new Item();
            items.add(item);
            changeShape(item);
        });
        generateButton.setOnClickListener(v -> {
            generateXML();
        });
    }

    private void applyShape() {
        if (items.size() == 1) {
            node = items.get(0).shape;
        } else {
            Selector selector = new Selector();
            selector.items = items;
            node = selector;
        }
        adapter.notifyDataSetChanged();
        StyleApplicatorImpl applicator = new StyleApplicatorImpl();
        applicator.applyView(styleOutput, node);
    }

    private void changeShape(Item item) {
        //处理用户选择状态
        List<Item.State> states = new ArrayList<>();
        showChooseStatesDialog(item, new OnChooseStatesListener() {
            @Override
            public void onChoose(int position, boolean value) {
                String name = ItemStateTranslator.XML_NAMES[position / 2];
                String chineseName = ItemStateTranslator.CHINESE_NAMES[position];
                remove(states, name, !value);
                Item.State state = new Item.State();
                state.name = name;
                state.chineseName = chineseName;
                state.value = (position % 2 == 0);
                states.add(state);
            }

            @Override
            public void onCommit() {
                item.states = states;
                showEditShapeDialog(item);
            }
        });
    }

    private void remove(List<Item.State> states, String state, boolean value) {
        Iterator<Item.State> iterator = states.iterator();
        while (iterator.hasNext()) {
            Item.State st = iterator.next();
            if (st.name.equals(state) && st.value == value) {
                iterator.remove();
                break;
            }
        }
    }

    /**
     * 生成XML
     */
    private void generateXML() {
        TiecodeProject project = (TiecodeProject) Platform.getProject();
        String filename = fileNameInput.getText().trim();
        if (filename.isEmpty()) {
            Toast.makeText(getActivity(), "请输入文件名", Toast.LENGTH_SHORT).show();
            return;
        }
        File file = project.getChildFile("样式" + File.separator + filename + ".xml");
        String result = SerializeUtils.serializeStyleNode(node);
        try {
            FileUtils.writeFile(result, file);
            Toast.makeText(getActivity(), "已生成到工程样式文件夹下", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("InflateParams")
    private void showEditShapeDialog(Item item) {
        //加载对话框布局
        Activity activity = getActivity();
        View rootView = LayoutInflater.from(activity).inflate(R.layout.dialog_drawable_shape_edit, null);
        QiProgressInputField progressInput = rootView.findViewById(R.id.edit_shape_radius);
        QiSelectionInputField solidInput = rootView.findViewById(R.id.edit_shape_solid);
        QiSelectionInputField strokeInput = rootView.findViewById(R.id.edit_shape_stroke);
        QiTextInputField widthInput = rootView.findViewById(R.id.edit_shape_stroke_width);
        solidInput.setSelectButtonListener(v -> {
            showChooseColorDialog(solidInput);
        });
        strokeInput.setSelectButtonListener(v -> {
            showChooseColorDialog(strokeInput);
        });
        //显示对话框
        QiBottomDialog dialog = QiBottomDialog.make(activity);
        dialog.setTitle("编辑");
        dialog.setContentView(rootView);
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item.shape == null) {
                    item.shape = new Shape();
                    item.shape.shape = "rectangle";
                }
                String radius = progressInput.getText().trim();
                if (!radius.isEmpty()) {
                    try {
                        //如果能解析为整数，说明没带单位，则默认加上px
                        Integer.parseInt(radius);
                        radius += "px";
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                    Corners corners = new Corners();
                    corners.radius = radius;
                    item.shape.corners = corners;
                }
                String solidColor = solidInput.getText().trim();
                if (!solidColor.isEmpty()) {
                    Solid solid = new Solid();
                    solid.color = solidColor;
                    item.shape.solid = solid;
                }
                String strokeColor = strokeInput.getText().trim();
                String strokeWidth = widthInput.getText().trim();
                if (!strokeColor.isEmpty() && !strokeWidth.isEmpty()) {
                    Stroke stroke = new Stroke();
                    stroke.color = strokeColor;
                    stroke.width = strokeWidth;
                    item.shape.stroke = stroke;
                }
                adapter.notifyDataSetChanged();
                applyShape();
                dialog.dismiss();
            }
        });
    }

    private void showChooseColorDialog(QiSelectionInputField target) {
        ColorPickerDialog dialog = new ColorPickerDialog(this);
        dialog.setConfirmButtonText(R.string.dialog_button_ok);
        dialog.setCancelable(false);
        dialog.show();
        dialog.setOnColorPickListener((colorInt, colorHex, colorString) -> {
            target.setText(colorString);
        });
    }

    private void showChooseStatesDialog(Item item, OnChooseStatesListener listener) {
        QiBottomCheckListDialog dialog = QiBottomCheckListDialog.make(getActivity());
        dialog.setTitle("选择状态");
        dialog.setItems(ItemStateTranslator.CHINESE_NAMES, new QiBottomCheckListDialog.OnItemCheckedListener() {
            @Override
            public void onChecked(boolean checked, int index) {
                listener.onChoose(index, checked);
            }
        });
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onCommit();
                dialog.dismiss();
            }
        });
        if (item.states != null) {
            for (int i = 0; i < item.states.size(); i++) {
                Item.State state = item.states.get(i);
                int index = -1;
                for (int j = 0; j < ItemStateTranslator.CHINESE_NAMES.length; j++) {
                    if (state.chineseName.equals(ItemStateTranslator.CHINESE_NAMES[j])) {
                        index = j;
                    }
                }
                if (index != -1) {
                    dialog.setChecked(index, true);
                    listener.onChoose(index, true);
                }
            }
        }
    }

    @Override
    public boolean onBack() {
        setResult(Activity.RESULT_OK);
        return super.onBack();
    }

    private interface OnChooseStatesListener {
        void onChoose(int position, boolean value);
        void onCommit();
    }
}
