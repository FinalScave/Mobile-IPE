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
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.qiplat.open.ui.module.text.QiTextView;
import com.rapid.android.ui.widget.setting.TextSwitchItemView;
import com.rapid.api.component.widget.item.ITextSwitchItemView;
import com.rapid.util.android.ContextUtils;

import cn.tiecode.R;
import cn.tiecode.android.layout.widget.NestedExpandableListView;
import cn.tiecode.android.layout.widget.TLYLayoutDesigner;
import cn.tiecode.android.layout.widget.TLYTreeView;

/**
 * 布局设计界面左侧栏
 * @author Scave
 */
public class DesignLeftFragment extends Fragment implements View.OnClickListener {
    private TLYTreeView treeView;

    private TLYLayoutDesigner.ViewNode copiedViewNode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_design_left, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        treeView = view.findViewById(R.id.layout_design_left_struct);
        NestedScrollView rootView = view.findViewById(R.id.layout_design_left_root);
        TextSwitchItemView actionBarView = view.findViewById(R.id.layout_design_left_actionbar);
        TextSwitchItemView statusBarView = view.findViewById(R.id.layout_design_left_statusbar);
        NestedExpandableListView expandableListView = view.findViewById(R.id.layout_design_left_exv);
        QiTextView moveUpButton = view.findViewById(R.id.layout_design_left_up);
        QiTextView moveDownButton = view.findViewById(R.id.layout_design_left_down);
        QiTextView copyButton = view.findViewById(R.id.layout_design_left_copy);
        QiTextView pasteButton = view.findViewById(R.id.layout_design_left_paste);
        QiTextView deleteButton = view.findViewById(R.id.layout_design_left_delete);
        rootView.setOnClickListener(v -> {
            //空事件，仅用于拦截焦点，防止侧边栏点击穿透
        });

        actionBarView.setButtonChecked(((TieAppLayoutDesign)requireActivity()).getActionBarOriginEnabled());
        actionBarView.setButtonListener(new ITextSwitchItemView.OnCheckedChangeListener() {
            @Override
            public void onChange(ITextSwitchItemView view, boolean isChecked) {
                ((TieAppLayoutDesign) requireActivity()).setActionBarEnabled(isChecked);
            }
        });

        statusBarView.setButtonChecked(((TieAppLayoutDesign) requireActivity()).getStatusBarOriginEnabled());
        statusBarView.setButtonListener(new ITextSwitchItemView.OnCheckedChangeListener() {
            @Override
            public void onChange(ITextSwitchItemView view, boolean isChecked) {
                ((TieAppLayoutDesign) requireActivity()).setStatusBarEnabled(isChecked);
            }
        });

        TieAppLayoutDesign activity = (TieAppLayoutDesign) requireActivity();
        ComponentAdapter componentAdapter = new ComponentAdapter(activity, activity.components, activity.layouts);
        expandableListView.setAdapter(componentAdapter);
        expandableListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                if (groupPosition == 0) {
                    activity.addComponent(activity.components.get(childPosition));
                } else if (groupPosition == 1) {
                    activity.addComponent(activity.layouts.get(childPosition));
                }
                return true;
            }
        });

        //加载布局结构
        TLYLayoutDesigner.ViewNode rootNode = activity.getRootViewNode();
        loadTree(rootNode);

        //设置小工具按钮功能
        moveUpButton.setOnClickListener(this);
        moveDownButton.setOnClickListener(this);
        copyButton.setOnClickListener(this);
        pasteButton.setOnClickListener(this);
        deleteButton.setOnClickListener(this);
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.layout_design_left_up) {
            ((TieAppLayoutDesign) requireActivity()).moveUp();
        } else if (id == R.id.layout_design_left_down) {
            ((TieAppLayoutDesign) requireActivity()).moveDown();
        } else if (id == R.id.layout_design_left_copy) {
            this.copiedViewNode = ((TieAppLayoutDesign) requireActivity()).getViewNode();
        } else if (id == R.id.layout_design_left_paste) {
            if (copiedViewNode == null) {
                Toast.makeText(requireContext(), "当前没有复制任何组件节点", Toast.LENGTH_SHORT).show();
            } else {
                ((TieAppLayoutDesign) requireActivity()).pasteNode(copiedViewNode);
            }
        } else if (id == R.id.layout_design_left_delete) {
            ((TieAppLayoutDesign) requireActivity()).delete();
        }
    }

    public void selectViewNode(TLYLayoutDesigner.ViewNode viewNode) {
        treeView.selectViewNode(viewNode);
    }

    public void loadTree(TLYLayoutDesigner.ViewNode rootNode) {
        if (rootNode != null) {
            treeView.setLineColor(ContextUtils.getColor(requireContext(), R.color.textColorPrimary));
            treeView.setData(rootNode);
        }
    }

    public void updateTreeView() {
        treeView.update();
    }

    public void unselectAll() {
        treeView.unselectAll();
    }
}
