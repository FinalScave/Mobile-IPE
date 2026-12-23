package cn.tiecode.android.layout.page;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.qiplat.open.ui.module.bar.QiToolBar;
import com.qiplat.open.ui.module.text.QiTextView;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.android.ui.widget.input.TextInputField;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.Project;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import cn.tiecode.R;
import cn.tiecode.android.layout.widget.TLYLayoutDesigner;
import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.tool.TiecodeSdk;
import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCTLYParsingResult;
import cn.tiecode.compiler.ide.TCViewClassInfo;
import cn.tiecode.compiler.ide.TCViewClassInfoResult;
import cn.tiecode.compiler.ide.tly.TLYEntity;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYStringifier;
import cn.tiecode.foundation.lang.tie.TCIDEBridge;
import cn.tiecode.foundation.menu.editor.action.EditLayoutAction;
import dalvik.system.DexClassLoader;

/**
 * 布局设计界面
 * @author Scave
 */
public class TieAppLayoutDesign extends AppCompatActivity {
    public final static String CURRENT_PATH = "current_path";
    private QiToolBar actionBar;
    private TLYLayoutDesigner designer;

    private DrawerLayout drawerLayout;
    private DesignLeftFragment leftFragment;
    private DesignRightFragment rightFragment;
    private String tlyFilePath;
    public List<TCViewClassInfo> components = new ArrayList<>();
    public List<TCViewClassInfo> layouts = new ArrayList<>();
    public TLYLayoutDesigner.ViewNode viewNode;
    private TCIDEService ideService;
    private int openedGravity;
    private String currentPath;

    private boolean isShowActionBar = false;
    private boolean isShowStatusBar = false;
    private boolean isShowActionBar_origin = true;
    private boolean isShowStatusBar_origin = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setDarkMode(SettingUtils.isDarkMode());
//        setActionBarEnabled(false);
        setContentView(R.layout.activity_tiecode_layout_design);

        Intent intent = getIntent();
        this.currentPath = intent.getStringExtra(CURRENT_PATH);
        this.isShowActionBar_origin = intent.getBooleanExtra("isShowActionBar",true);
        this.isShowActionBar = intent.getBooleanExtra("isShowActionBar",false);
        this.isShowStatusBar_origin = intent.getBooleanExtra("isShowStatusBar",true);
        this.isShowStatusBar = intent.getBooleanExtra("isShowStatusBar",false);
        if (currentPath == null) {
            Project project = Platform.getProject();
            currentPath = project.getProjectDir().getPath();
        }
        ideService = TCIDEBridge.getIDEService();
        initViews();
        initFragments();
        scanComponents();
        designer.setCurrentPath(currentPath);
        loadLayout();
        checkFirstUse();
    }

    public String getCurrentPath() {
        return currentPath;
    }

    private void scanComponents() {
        TCViewClassInfoResult classInfoResult = ideService.scanUIClasses();
        if (classInfoResult == null) {
            return;
        }
        designer.setViewClassInfoList(classInfoResult.viewClasses);
        designer.setRuntimeInfo(
                classInfoResult.componentClassName,
                classInfoResult.layoutClassName,
                classInfoResult.unknownClassName,
                classInfoResult.layoutAddMethodName
        );
        designer.setBasicProperties(classInfoResult.basicProperties);
        rightFragment.attachBasicProperties(classInfoResult.basicProperties);
        if (classInfoResult.viewClasses == null) {
            return;
        }
        for (TCViewClassInfo viewClass : classInfoResult.viewClasses) {
            if (viewClass.isContainer) {
                layouts.add(viewClass);
            } else {
                components.add(viewClass);
            }
        }
    }

    private void loadLayout() {
        TiecodeSdk tiecodeSdk = Platform.getService(ProjectServiceKeys.TOOLCHAIN).getTool(TiecodeApiKeys.TIECODE_SDK);
        File layoutDex;
        try {
            layoutDex = prepareLayoutDex(tiecodeSdk.androidLayoutDex().get());
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "布局设计器加载失败", Toast.LENGTH_SHORT).show();
            return;
        }
        DexClassLoader classLoader = new DexClassLoader(
                layoutDex.getPath(),
                getCodeCacheDir().getPath(),
                null,
                getClassLoader()
        );
        designer.setClassLoader(classLoader);
        Intent intent = getIntent();
        tlyFilePath = intent.getStringExtra(EditLayoutAction.KEY_LAYOUT_FILE);
        if (tlyFilePath == null) {
            chooseDefaultLayout();
            return;
        }
        try {
            String tlyText = FileUtils.readFile(tlyFilePath);
            if (tlyText.trim().isEmpty()) {
                chooseDefaultLayout();
                return;
            }
            TCTLYParsingResult parsingResult = ideService.parseTLYEntity(tlyText);
            if (parsingResult == null || parsingResult.root == null) {
                chooseDefaultLayout();
                return;
            }
            designer.loadEntity(parsingResult.root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private File prepareLayoutDex(File source) throws IOException {
        File dexDir = new File(getCodeCacheDir(), "tiecode-layout");
        if (!dexDir.exists() && !dexDir.mkdirs()) {
            throw new IOException("Failed to create layout dex dir: " + dexDir);
        }
        File target = new File(dexDir, "android-layout-" + source.lastModified() + "-" + source.length() + ".lpk");
        if (!target.exists() || target.length() != source.length()) {
            target.setWritable(true);
            copyFile(source, target);
        }
        if (!target.setReadOnly() && target.canWrite()) {
            throw new IOException("Failed to make layout dex read-only: " + target);
        }
        return target;
    }

    private void copyFile(File source, File target) throws IOException {
        if (!source.exists() || !source.isFile()) {
            throw new IOException("Layout dex not found: " + source);
        }
        try (FileInputStream input = new FileInputStream(source);
             FileOutputStream output = new FileOutputStream(target);
             FileChannel inputChannel = input.getChannel();
             FileChannel outputChannel = output.getChannel()) {
            outputChannel.transferFrom(inputChannel, 0, inputChannel.size());
        }
    }

    private final static String KEY_FIRST_USE = "TIEAPP_LAYOUT_DESIGN_FIRST_START";

    private void checkFirstUse() {
        SharedPreferences sharedPreferences = Platform.getSharedPreferences();
        boolean firstUse = sharedPreferences.getBoolean(KEY_FIRST_USE, true);
        if (firstUse) {
            String content = null;
            try {
                content = AssetUtils.readAsset(this, "data/tieapp_layout_notice.txt");
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
            QiBottomDialog dialog = QiBottomDialog.make(this);
            dialog.setTitle("警告");
            dialog.setContent(content);
            dialog.setCancelable(false);
            dialog.setPositiveButton("朕知道了", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sharedPreferences.putBoolean(KEY_FIRST_USE, false);
                    sharedPreferences.commit();
                    dialog.dismiss();
                }
            });
            dialog.setNegativeButton("我已阅读", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sharedPreferences.putBoolean(KEY_FIRST_USE, false);
                    sharedPreferences.commit();
                    dialog.dismiss();
                }
            });
        }
    }

    private void initFragments() {
        this.leftFragment = new DesignLeftFragment();
        this.rightFragment = new DesignRightFragment();
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.add(R.id.layout_design_left_root, leftFragment);
        transaction.add(R.id.layout_design_right_root, rightFragment);
        transaction.commit();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initViews() {
        this.actionBar = findViewById(R.id.layout_design_actionbar);
        drawerLayout = findViewById(R.id.layout_designer_drawer);
        designer = findViewById(R.id.layout_design_view);
        QiTextView leftButton = findViewById(R.id.layout_design_left_tool);
        QiTextView rightButton = findViewById(R.id.layout_design_right_tool);
        leftButton.setOnTouchListener(new MoveListener());
        rightButton.setOnTouchListener(new MoveListener());

        if (isShowActionBar){
            actionBar.setVisibility(View.VISIBLE);
        }

        if(Objects.equals(getIntent().getStringExtra("type"), "组件容器")){
            actionBar.setVisibility(View.GONE);
        }

        designer.setOnStateFailedListener(new TLYLayoutDesigner.OnStateFailedListener() {
            @Override
            public void onFailed(String message) {
                Toast.makeText(TieAppLayoutDesign.this, message, Toast.LENGTH_SHORT).show();
            }
        });
        designer.setOnViewNodeSelectListener(new TLYLayoutDesigner.OnViewNodeSelectListener() {
            @Override
            public void onSelect(TLYLayoutDesigner.ViewNode viewNode) {
                TieAppLayoutDesign.this.viewNode = viewNode;
                leftFragment.selectViewNode(viewNode);
                rightFragment.attachViewClassInfo(findViewClassInfo(viewNode), findParentViewClassInfo(viewNode));
                rightFragment.setComponentName(TLYOperator.getEntityName(viewNode.entity));
            }
        });
        leftButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        rightButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.END);
                rightFragment.attachViewClassInfo(findViewClassInfo(viewNode), findParentViewClassInfo(viewNode));
            }
        });
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    openedGravity = GravityCompat.START;
                    leftFragment.updateTreeView();
                } else if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                    openedGravity = GravityCompat.END;
                    rightFragment.updateData();
                }
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                if (openedGravity == GravityCompat.END) {
                    if (viewNode != null) {
                        viewNode.applyProperties();
                    }
                }
                openedGravity = Gravity.NO_GRAVITY;
            }

            @Override
            public void onDrawerStateChanged(int newState) {

            }
        });
    }

    private void chooseDefaultLayout() {
        if (layouts.isEmpty()) {
            Toast.makeText(this, "未找到可用根布局", Toast.LENGTH_SHORT).show();
            return;
        }
        QiBottomDialog dialog = QiBottomDialog.make(this);
        dialog.setTitle("选择默认根布局");
        dialog.setCancelable(false);

        LinearLayout contentView = new LinearLayout(this);
        contentView.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(16);
        contentView.setPadding(padding, 0, padding, padding);

        TextInputField searchView = new TextInputField(this);
        searchView.hideTitle();
        searchView.setHint("搜索布局");
        searchView.getEditView().setSingleLine(true);
        contentView.addView(searchView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        RecyclerView recyclerView = new RecyclerView(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        RootLayoutAdapter adapter = new RootLayoutAdapter(layouts, dialog);
        recyclerView.setAdapter(adapter);
        contentView.addView(recyclerView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(320)
        ));

        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        dialog.setContentView(contentView);
        dialog.show();
    }

    private Map<String, Integer> getSimpleClassNameCount(List<TCViewClassInfo> classInfos) {
        Map<String, Integer> simpleNameCount = new HashMap<>();
        for (TCViewClassInfo classInfo : classInfos) {
            String simpleName = getSimpleClassName(classInfo.name);
            Integer count = simpleNameCount.get(simpleName);
            simpleNameCount.put(simpleName, count == null ? 1 : count + 1);
        }
        return simpleNameCount;
    }

    private String getDisplayClassName(TCViewClassInfo classInfo, Map<String, Integer> simpleNameCount) {
        String simpleName = getSimpleClassName(classInfo.name);
        Integer count = simpleNameCount.get(simpleName);
        return count != null && count > 1 ? classInfo.name : simpleName;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class RootLayoutAdapter extends RecyclerView.Adapter<RootLayoutAdapter.ViewHolder> {
        private final List<TCViewClassInfo> allLayouts;
        private final List<TCViewClassInfo> filteredLayouts = new ArrayList<>();
        private final Map<String, Integer> simpleNameCount;
        private final QiBottomDialog dialog;

        RootLayoutAdapter(List<TCViewClassInfo> layouts, QiBottomDialog dialog) {
            this.allLayouts = layouts;
            this.dialog = dialog;
            this.simpleNameCount = getSimpleClassNameCount(layouts);
            filter("");
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_design_root_layout, parent, false);
            QiTextView titleView = itemView.findViewById(R.id.root_layout_item_title);
            return new ViewHolder(itemView, titleView);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            TCViewClassInfo layout = filteredLayouts.get(position);
            holder.titleView.setText(getDisplayClassName(layout, simpleNameCount));
            holder.itemView.setOnClickListener(v -> {
                designer.loadDefaultEntity(layout.name);
                leftFragment.loadTree(designer.getRootViewNode());
                dialog.dismiss();
            });
        }

        @Override
        public int getItemCount() {
            return filteredLayouts.size();
        }

        void filter(String keyword) {
            filteredLayouts.clear();
            String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
            for (TCViewClassInfo layout : allLayouts) {
                if (matches(layout, normalizedKeyword)) {
                    filteredLayouts.add(layout);
                }
            }
            notifyDataSetChanged();
        }

        private boolean matches(TCViewClassInfo layout, String keyword) {
            if (keyword.isEmpty()) {
                return true;
            }
            String displayName = getDisplayClassName(layout, simpleNameCount);
            return containsIgnoreCase(displayName, keyword)
                    || containsIgnoreCase(layout.name, keyword)
                    || containsIgnoreCase(layout.mangledName, keyword);
        }

        private boolean containsIgnoreCase(String text, String keyword) {
            return text != null && text.toLowerCase(Locale.ROOT).contains(keyword);
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            final QiTextView titleView;

            ViewHolder(@NonNull View itemView, QiTextView titleView) {
                super(itemView);
                this.titleView = titleView;
            }
        }
    }

    public boolean checkDuplicateName(String name) {
        return designer.checkDuplicateName(name);
    }

    public TLYLayoutDesigner.ViewNode getRootViewNode() {
        return designer.getRootViewNode();
    }

    public TCViewClassInfo findViewClassInfo(TLYLayoutDesigner.ViewNode viewNode) {
        if (viewNode == null) {
            return null;
        }
        String className = TLYOperator.getEntityClass(viewNode.entity);
        String simpleClassName = TLYOperator.getEntitySimpleClass(viewNode.entity);
        TCViewClassInfo viewClassInfo = findViewClassInfo(layouts, className, simpleClassName);
        if (viewClassInfo != null) {
            return viewClassInfo;
        }
        return findViewClassInfo(components, className, simpleClassName);
    }

    private TCViewClassInfo findParentViewClassInfo(TLYLayoutDesigner.ViewNode viewNode) {
        if (viewNode == null || viewNode.entity == null || viewNode.entity.parent == null) {
            return null;
        }
        String className = TLYOperator.getEntityClass(viewNode.entity.parent);
        String simpleClassName = TLYOperator.getEntitySimpleClass(viewNode.entity.parent);
        return findViewClassInfo(layouts, className, simpleClassName);
    }

    private TCViewClassInfo findViewClassInfo(List<TCViewClassInfo> classInfos, String className, String simpleClassName) {
        for (TCViewClassInfo classInfo : classInfos) {
            if (isSameClass(classInfo.name, className, simpleClassName)
                    || isSameClass(classInfo.mangledName, className, simpleClassName)) {
                return classInfo;
            }
        }
        return null;
    }

    private boolean isSameClass(String candidate, String className, String simpleClassName) {
        if (candidate == null) {
            return false;
        }
        return candidate.equals(className) || getSimpleClassName(candidate).equals(simpleClassName);
    }

    private String getSimpleClassName(String className) {
        if (className == null) {
            return "";
        }
        int index = className.lastIndexOf('.');
        if (index >= 0) {
            return className.substring(index + 1);
        }
        return className;
    }

    /**
     * 将节点前移
     */
    public void moveUp() {
        if (viewNode == null) {
            Toast.makeText(this, "当前没有选中任何节点", Toast.LENGTH_SHORT).show();
            return;
        }
        viewNode.moveUp();
        leftFragment.updateTreeView();
        leftFragment.selectViewNode(viewNode);
    }

    /**
     * 将节点后移
     */
    public void moveDown() {
        if (viewNode == null) {
            Toast.makeText(this, "当前没有选中任何节点", Toast.LENGTH_SHORT).show();
            return;
        }
        viewNode.moveDown();
        leftFragment.updateTreeView();
        leftFragment.selectViewNode(viewNode);
    }

    /**
     * 粘贴一个节点
     * @param copied 复制的节点
     */
    public void pasteNode(TLYLayoutDesigner.ViewNode copied) {
        if (viewNode == null) {
            Toast.makeText(this, "当前没有选中任何节点", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isContainerView(viewNode)){
            viewNode.paste(copied);
            leftFragment.updateTreeView();
        }else {
            Toast.makeText(this, "只能粘贴到布局组件中", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 判断当前节点组件是否为 布局组件
     *
     * @param viewNode 需要判断的节点
     * @return 真或假
     */
    private boolean isContainerView(TLYLayoutDesigner.ViewNode viewNode){
        String className = TLYOperator.getEntityClass(viewNode.entity);
        String simpleClassName = TLYOperator.getEntitySimpleClass(viewNode.entity);
        for (TCViewClassInfo classInfo : layouts) {
            if (isSameClass(classInfo.name, className, simpleClassName)
                    || isSameClass(classInfo.mangledName, className, simpleClassName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 删除当前选中节点
     */
    public void delete() {
        if (viewNode == null) {
            Toast.makeText(this, "当前没有选中任何节点", Toast.LENGTH_SHORT).show();
            return;
        }
        viewNode.delete();
        leftFragment.updateTreeView();
        leftFragment.unselectAll();
        viewNode = null;
    }

    public TLYLayoutDesigner.ViewNode getViewNode() {
        return viewNode;
    }

    /**
     * 向当前ViewNode添加一个组件
     * @param viewClassInfo 组件类型信息
     */
    public void addComponent(TCViewClassInfo viewClassInfo) {
        if (viewNode == null) {
            Toast.makeText(this, "当前未选中任何组件", Toast.LENGTH_SHORT).show();
            return;
        }
        viewNode.addNewChild(viewClassInfo);
        leftFragment.updateTreeView();
    }

    /**
     * 设置是否开启标题栏
     * @param enabled 是否开启
     */
    public void setActionBarEnabled(boolean enabled) {
        if (actionBar == null) {
            return;
        }
        if (enabled) {
            actionBar.setVisibility(View.VISIBLE);
        } else {
            actionBar.setVisibility(View.GONE);
        }
        this.isShowActionBar = enabled;
    }

    public boolean getActionBarOriginEnabled(){
        return isShowActionBar_origin;
    }

    public boolean getStatusBarOriginEnabled(){
        return isShowStatusBar_origin;
    }

    /**
     * 设置是否显示状态栏
     * @param enabled 是否开启
     */
    public  void setStatusBarEnabled(boolean enabled){
        this.isShowStatusBar = enabled;
    }

//    /**
//     * 设置夜间模式
//     * @param dark 是否为夜间模式
//     */
//    private void setDarkMode(boolean dark) {
//        if (dark) {
//            setTheme(R.style.LayoutDarkTheme);
//        } else {
//            setTheme(R.style.LayoutLightTheme);
//        }
//    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent();
        TLYEntity rootEntity = designer.getRootEntity();
        TLYStringifier stringifier = new TLYStringifier();
        String tlyText = stringifier.printTLYEntity(rootEntity);
        try {
            FileUtils.writeFile(tlyText, tlyFilePath);
            intent.putExtra(EditLayoutAction.KEY_LAYOUT_FILE, tlyFilePath);
            if (isShowActionBar == isShowActionBar_origin){
                intent.putExtra("hasActionBarChanged",false);
            } else {
                intent.putExtra("hasActionBarChanged",true);
                intent.putExtra("isShowActionBar",isShowActionBar);
            }

            if (isShowStatusBar == isShowStatusBar_origin){
                intent.putExtra("hasStatusBarChanged",false);
            } else {
                intent.putExtra("hasStatusBarChanged",true);
                intent.putExtra("isShowStatusBar",isShowStatusBar);
            }

            setResult(RESULT_OK, intent);
        } catch (IOException e) {
            e.printStackTrace();
        }
        super.onBackPressed();
    }

    /**
     * 工具按钮的移动监听器
     */
    @SuppressLint("ClickableViewAccessibility")
    static class MoveListener implements View.OnTouchListener {
        int downY = 0;
        float markedY = 0;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int y = (int) event.getRawY();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downY = y;
                    markedY = v.getTranslationY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    v.setTranslationY(y - downY + markedY);
                    break;
            }
            return false;
        }
    }
}
