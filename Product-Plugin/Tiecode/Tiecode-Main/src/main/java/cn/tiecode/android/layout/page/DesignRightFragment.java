package cn.tiecode.android.layout.page;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.qiplat.open.ui.module.text.QiTextView;
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;

import java.util.ArrayList;
import java.util.List;

import cn.tiecode.R;
import cn.tiecode.android.layout.property.editor.*;
import cn.tiecode.android.layout.widget.TLYLayoutDesigner;
import cn.tiecode.api.android.layout.editor.PropertyEditListener;
import cn.tiecode.api.android.layout.editor.PropertyEditor;
import cn.tiecode.compiler.ide.TCViewClassInfo;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 布局设计界面右侧栏
 *
 * @author Scave
 */
public class DesignRightFragment extends Fragment {
    private final PropertyEditorRegistry propertyEditors = new PropertyEditorRegistry();
    private final List<TCViewEditableProperty> basicProperties = new ArrayList<>();
    private final List<TCViewEditableProperty> extraProperties = new ArrayList<>();
    private final List<TCViewEditableProperty> layoutProperties = new ArrayList<>();

    private QiTextView nameView;
    private PropertyAdapter adapter;
    private TLYLayoutDesigner.ViewNode viewNode;

    public void attachBasicProperties(List<TCViewEditableProperty> basicProperties) {
        this.basicProperties.clear();
        if (basicProperties != null) {
            this.basicProperties.addAll(basicProperties);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    public void attachViewClassInfo(TCViewClassInfo viewClassInfo, TCViewClassInfo parentClassInfo) {
        TLYLayoutDesigner.ViewNode viewNode = ((TieAppLayoutDesign) requireActivity()).viewNode;
        this.viewNode = viewNode;
        extraProperties.clear();
        layoutProperties.clear();
        if (viewClassInfo != null) {
            if (viewClassInfo.viewProperties != null) {
                extraProperties.addAll(viewClassInfo.viewProperties);
            }
        }
        if (parentClassInfo != null && parentClassInfo.containerProperties != null) {
            layoutProperties.addAll(parentClassInfo.containerProperties);
        }
        if (adapter != null) {
            adapter.setEntity(viewNode == null ? null : viewNode.entity);
            adapter.notifyDataSetChanged();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_design_right, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        QiLinearLayout rootView = view.findViewById(R.id.layout_design_right_root);
        rootView.setOnClickListener(v -> {
            //空事件，仅用于拦截焦点，防止侧边栏点击穿透
        });
        nameView = view.findViewById(R.id.layout_design_right_name);
        ExpandableListView expandableListView = view.findViewById(R.id.layout_design_right_exv);
        adapter = new PropertyAdapter(requireContext(), basicProperties, extraProperties, layoutProperties);
        if (viewNode != null) {
            adapter.setEntity(viewNode.entity);
        }
        expandableListView.setAdapter(adapter);
        expandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                if (viewNode == null) {
                    return true;
                }
                TCViewEditableProperty methodSymbol;
                if (groupPosition == 0) {
                    methodSymbol = basicProperties.get(childPosition);
                } else if (groupPosition == 1) {
                    methodSymbol = extraProperties.get(childPosition);
                } else if (groupPosition == 2) {
                    methodSymbol = layoutProperties.get(childPosition);
                } else {
                    if (childPosition == 0) {
                        editName();
                    }
                    return true;
                }
                String name = String.valueOf(methodSymbol.name);
                TLYProperty property = viewNode.entity.findProperty(name);
                boolean newAdd = false;
                //如果没有这个属性则新建
                if (property == null) {
                    property = TLYOperator.addEntityProperty(viewNode.entity, name);
                    newAdd = true;
                }
                if (groupPosition == 2) {
                    property.isAt = true;
                }
                PropertyEditor editor = propertyEditors.getEditor(methodSymbol);
                editProperty(editor, property, newAdd, methodSymbol);
                return true;
            }
        });
        registerEditors();
    }

    private void editName() {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(requireContext());
        dialog.setTitle("属性-名称");
        dialog.setInputTitle("请输入名称(不能重复)");
        String entityName = TLYOperator.getEntityName(viewNode.entity);
        if (entityName == null) {
            dialog.setText("");
        } else {
            dialog.setText(entityName);
        }
        dialog.setPositiveButton("确定", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = dialog.getText();
                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "名称不能为空", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Character.isJavaIdentifierStart(name.charAt(0))) {
                    Toast.makeText(requireContext(), "名称必须为合法标识符", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (((TieAppLayoutDesign) requireActivity()).checkDuplicateName(name)) {
                    viewNode.setName(name);
                    adapter.notifyDataSetChanged();
                    setComponentName(name);
                    dialog.dismiss();
                } else {
                    Toast.makeText(requireContext(), "名称: \"" + name + "\"重复", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void editProperty(PropertyEditor editor,
                              TLYProperty property, boolean newAdd, TCViewEditableProperty symbol) {
        editor.edit(requireContext(), property, symbol,
                new PropertyEditListener() {
                    @Override
                    public void onSuccess() {
                        if (newAdd) {
                            viewNode.entity.properties.add(property);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFail(String error) {
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerEditors() {
        String currentPath = ((TieAppLayoutDesign) requireActivity()).getCurrentPath();
        propertyEditors.setDefaultEditor(new DefaultPropertyEditor());
        propertyEditors.registerEditor("图片资源", new ImageSelector(currentPath));
        propertyEditors.registerEditor("阴影", new ElevationEditor());
        propertyEditors.registerEditor("卡片阴影", new ElevationEditor());
        propertyEditors.registerEditor("透明度", new AlphaEditor());
        propertyEditors.registerEditor("旋转角", new RotationAngelEditor());
        propertyEditors.registerEditor("X轴旋转角", new RotationXAngelEditor());
        propertyEditors.registerEditor("Y轴旋转角", new RotationYAngelEditor());
        propertyEditors.registerEditor("对齐方式", new GravityPropertyEditor());
        propertyEditors.registerEditor("布局对齐方式", new GravityPropertyEditor());
        propertyEditors.registerEditor("背景颜色", new ColorPropertyEditor());
        propertyEditors.registerEditor("字体颜色", new ColorPropertyEditor());
        propertyEditors.registerEditor("提示文本颜色", new ColorPropertyEditor());
        propertyEditors.registerEditor("输入方式", new InputTypePropertyEditor());
        propertyEditors.registerEditor("宽度比例", new WidthPercentageEditor());
        propertyEditors.registerEditor("高度比例", new HeightPercentageEditor());
        propertyEditors.registerEditor("拉伸方式", new ScaleTypeEditor());
    }

    //更新项目
    public void updateData() {
        adapter.notifyDataSetChanged();
    }

    /**
     * 设置当前编辑的组件名称
     * @param name 组件名称
     */
    @SuppressLint("SetTextI18n")
    public void setComponentName(String name) {
        if (nameView == null) {
            return;
        }
        nameView.setText("组件：" + name);
    }
}
