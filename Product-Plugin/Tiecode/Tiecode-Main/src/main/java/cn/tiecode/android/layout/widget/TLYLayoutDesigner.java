package cn.tiecode.android.layout.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsoluteLayout;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.open.ui.util.DensityUtils;
import com.rapid.util.math.Numbers;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cn.tiecode.android.layout.property.applicator.DefaultPropertyApplicator;
import cn.tiecode.android.layout.property.applicator.ImagePropertyApplicator;
import cn.tiecode.android.layout.util.ScreenUtils;
import cn.tiecode.api.android.layout.applicator.PropertyApplicator;
import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCTLYParsingResult;
import cn.tiecode.compiler.ide.TCViewClassInfo;
import cn.tiecode.compiler.ide.TCViewEditableProperty;
import cn.tiecode.compiler.ide.tly.TLYClass;
import cn.tiecode.compiler.ide.tly.TLYEntity;
import cn.tiecode.compiler.ide.tly.TLYNodeCopier;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;
import cn.tiecode.foundation.lang.tie.TCIDEBridge;

/**
 * TLY布局设计器
 *
 * @author Scave
 */
public class TLYLayoutDesigner extends FrameLayout
        implements LayoutEditingDelegateView.EditingPresentation {
    private final static String DEFAULT_COMPONENT_CLASS_NAME = "com.google.component.ViewComponent";
    private final static String DEFAULT_LAYOUT_CLASS_NAME = "com.google.component.LayoutComponent";
    private final static String DEFAULT_UNKNOWN_CLASS_NAME = "结绳.安卓.未知组件";
    private final static String DEFAULT_LAYOUT_ADD_METHOD_NAME = "添加组件";
    private final static String AUTO_ADJUST_LAYOUT = "自适应布局";
    private final static String PROP_X = "横坐标比例";
    private final static String PROP_Y = "纵坐标比例";
    private final static String PROP_W = "宽度比例";
    private final static String PROP_H = "高度比例";
    private final static String TYPE_IMAGE_RESOURCE = "图片资源";
    private final static String GET_VIEW = "getView";
    private final static String SET_TEXT = "内容";
    //当前选中控件的前景色
    private final static int COLOR_SELECTED = 0x30FF4000;
    //辅助线颜色
    private final static int COLOR_LINE = 0XFFFF4000;

    //组件类
    private Class<?> COMPONENT_CLASS;
    private Class<?> LAYOUT_CLASS;
    private Class<?> UNKNOWN_VIEW;
    //一些组件方法
    private Method METHOD_SET_TEXT;
    private Method METHOD_ADD;
    private Method METHOD_GET_VIEW;

    private TLYEntity rootEntity;
    private ViewNode rootViewNode;
    private ViewNode currentNode;
    private ClassLoader classLoader;
    private final List<ViewNode> viewNodes = new ArrayList<>();
    private final Set<String> names = new HashSet<>();
    private final Context context;
    private final Map<String, PropertyApplicator> propertyApplicators = new HashMap<>();
    private final PropertyApplicator defaultPropertyApplicator = new DefaultPropertyApplicator();
    private OnStateFailedListener stateFailedListener;
    private OnViewNodeSelectListener viewNodeSelectListener;
    private String currentPath;
    private LayoutEditingDelegateView delegateView;
    private final Map<String, String> classNameMap = new HashMap<>();
    private final Map<String, TCViewClassInfo> viewClassInfoMap = new HashMap<>();
    private final List<TCViewEditableProperty> basicProperties = new ArrayList<>();
    private final TLYNodeCopier tlyCopier = new TLYNodeCopier();
    private String componentClassName = DEFAULT_COMPONENT_CLASS_NAME;
    private String layoutClassName = DEFAULT_LAYOUT_CLASS_NAME;
    private String unknownClassName = DEFAULT_UNKNOWN_CLASS_NAME;
    private String layoutAddMethodName = DEFAULT_LAYOUT_ADD_METHOD_NAME;


    public TLYLayoutDesigner(@NonNull Context context) {
        this(context, null);
    }

    public TLYLayoutDesigner(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TLYLayoutDesigner(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView(context);
    }

    private void initView(Context context) {
        this.delegateView = new LayoutEditingDelegateView(context);
        delegateView.setEditingPresentation(this);
        addView(delegateView);
    }

    public void setViewClassInfoList(List<TCViewClassInfo> viewClassInfoList) {
        classNameMap.clear();
        viewClassInfoMap.clear();
        if (viewClassInfoList == null) {
            return;
        }
        for (TCViewClassInfo classInfo : viewClassInfoList) {
            if (classInfo == null || classInfo.name == null) {
                continue;
            }
            String runtimeName = classInfo.mangledName == null || classInfo.mangledName.isEmpty()
                    ? classInfo.name
                    : classInfo.mangledName;
            classNameMap.put(classInfo.name, runtimeName);
            classNameMap.put(getSimpleClassName(classInfo.name), runtimeName);
            classNameMap.put(runtimeName, runtimeName);
            classNameMap.put(getSimpleClassName(runtimeName), runtimeName);
            viewClassInfoMap.put(classInfo.name, classInfo);
            viewClassInfoMap.put(getSimpleClassName(classInfo.name), classInfo);
            viewClassInfoMap.put(runtimeName, classInfo);
            viewClassInfoMap.put(getSimpleClassName(runtimeName), classInfo);
        }
    }

    public void setBasicProperties(List<TCViewEditableProperty> basicProperties) {
        this.basicProperties.clear();
        if (basicProperties != null) {
            this.basicProperties.addAll(basicProperties);
        }
    }

    public void setRuntimeInfo(String componentClassName, String layoutClassName,
                               String unknownClassName, String layoutAddMethodName) {
        this.componentClassName = classNameOrDefault(componentClassName, DEFAULT_COMPONENT_CLASS_NAME);
        this.layoutClassName = classNameOrDefault(layoutClassName, DEFAULT_LAYOUT_CLASS_NAME);
        this.unknownClassName = classNameOrDefault(unknownClassName, DEFAULT_UNKNOWN_CLASS_NAME);
        this.layoutAddMethodName = classNameOrDefault(layoutAddMethodName, DEFAULT_LAYOUT_ADD_METHOD_NAME);
        if (classLoader != null) {
            initComponentClass();
        }
    }

    public void setCurrentPath(String path) {
        this.currentPath = path;
        registerPropertyApplicators();
    }

    public void setClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
        initComponentClass();
    }

    private void registerPropertyApplicators() {
        propertyApplicators.clear();
        ImagePropertyApplicator imagePropertyApplicator = new ImagePropertyApplicator(context, currentPath);
        propertyApplicators.put("背景图片", imagePropertyApplicator);
        propertyApplicators.put(TYPE_IMAGE_RESOURCE, imagePropertyApplicator);
    }

    private PropertyApplicator getPropertyApplicator(String propertyName) {
        PropertyApplicator applicator = propertyApplicators.get(propertyName);
        return applicator == null ? defaultPropertyApplicator : applicator;
    }

    private PropertyApplicator getPropertyApplicator(ViewNode viewNode, TLYProperty property) {
        TCViewEditableProperty editableProperty = findEditableProperty(viewNode, property);
        if (editableProperty != null && TYPE_IMAGE_RESOURCE.equals(editableProperty.type)) {
            PropertyApplicator applicator = propertyApplicators.get(TYPE_IMAGE_RESOURCE);
            return applicator == null ? defaultPropertyApplicator : applicator;
        }
        return getPropertyApplicator(TLYOperator.getPropertyName(property));
    }

    private TCViewEditableProperty findEditableProperty(ViewNode viewNode, TLYProperty property) {
        String propertyName = TLYOperator.getPropertyName(property);
        if (propertyName == null || viewNode == null || viewNode.entity == null) {
            return null;
        }
        if (property.isAt) {
            TLYEntity parent = viewNode.entity.parent;
            TCViewClassInfo parentClassInfo = findViewClassInfo(parent);
            return findEditableProperty(parentClassInfo == null ? null : parentClassInfo.containerProperties, propertyName);
        }
        TCViewEditableProperty editableProperty = findEditableProperty(basicProperties, propertyName);
        if (editableProperty != null) {
            return editableProperty;
        }
        TCViewClassInfo viewClassInfo = findViewClassInfo(viewNode.entity);
        return findEditableProperty(viewClassInfo == null ? null : viewClassInfo.viewProperties, propertyName);
    }

    private TCViewClassInfo findViewClassInfo(TLYEntity entity) {
        if (entity == null) {
            return null;
        }
        String className = TLYOperator.getEntityClass(entity);
        TCViewClassInfo classInfo = viewClassInfoMap.get(className);
        if (classInfo == null) {
            classInfo = viewClassInfoMap.get(TLYOperator.getEntitySimpleClass(entity));
        }
        return classInfo;
    }

    private TCViewEditableProperty findEditableProperty(List<TCViewEditableProperty> properties, String propertyName) {
        if (properties == null) {
            return null;
        }
        for (TCViewEditableProperty property : properties) {
            if (property == null) {
                continue;
            }
            if (propertyName.equals(property.name) || propertyName.equals(property.mangledName)) {
                return property;
            }
        }
        return null;
    }

    /**
     * 初始化一些必须的组件相关内容
     */
    private void initComponentClass() {
        try {
            COMPONENT_CLASS = findComponentClass(componentClassName);
            LAYOUT_CLASS = findComponentClass(layoutClassName);
            UNKNOWN_VIEW = findComponentClass(unknownClassName);
            //未知组件设置显示文本方法
            METHOD_SET_TEXT = UNKNOWN_VIEW.getMethod(SET_TEXT, String.class);
            METHOD_SET_TEXT.setAccessible(true);
            //结绳组件的getView方法
            METHOD_GET_VIEW = COMPONENT_CLASS.getMethod(GET_VIEW);
            METHOD_GET_VIEW.setAccessible(true);
            //布局组件的添加组件方法
            METHOD_ADD = LAYOUT_CLASS.getMethod(layoutAddMethodName, COMPONENT_CLASS);
            METHOD_ADD.setAccessible(true);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            e.printStackTrace();
            notifyStateFailed("布局设计器组件初始化失败：" + getErrorMessage(e));
        }
    }

    /**
     * 在当前ClassLoader中查找指定类名的类
     *
     * @param className 类名
     */
    private Class<?> findComponentClass(String className) throws ClassNotFoundException {
        String fullName = classNameMap.get(className);
        if (fullName == null) {
            fullName = className;
        }
        return classLoader.loadClass(fullName);
    }

    private static String getSimpleClassName(String className) {
        if (className == null) {
            return null;
        }
        int index = className.lastIndexOf('.');
        if (index >= 0) {
            return className.substring(index + 1);
        }
        return className;
    }

    private static String classNameOrDefault(String className, String defaultClassName) {
        return className == null || className.isEmpty() ? defaultClassName : className;
    }

    /**
     * 获取TLY根节点
     */
    public TLYEntity getRootEntity() {
        return this.rootEntity;
    }

    /**
     * 获取TLY根节点
     */
    public ViewNode getRootViewNode() {
        return this.rootViewNode;
    }

    /**
     * 检查重复名称
     *
     * @param name 欲检查名称
     */
    public boolean checkDuplicateName(String name) {
        return !names.contains(name);
    }

    /**
     * 加载TLY布局内容
     *
     * @param code 布局代码
     */
    public void loadString(String code) {
        TCIDEService ideService = TCIDEBridge.getIDEService();
        TCTLYParsingResult parsingResult = ideService.parseTLYEntity(code);
        loadEntity(parsingResult.root);
    }

    /**
     * 加载默认TLY节点
     * @param className 布局类名
     */
    public void loadDefaultEntity(String className) {
        TLYEntity entity = new TLYEntity();
        TLYClass clazz = new TLYClass();
        clazz.className = className;
        entity.typeClass = clazz;
        TLYOperator.setEntityName(entity, getSimpleClassName(className) + "1");
        TLYOperator.editEntityProperty(entity, "宽度", -1, false);
        TLYOperator.editEntityProperty(entity, "高度", -1, false);
        loadEntity(entity);
    }

    /**
     * 加载TLYEntity布局节点
     *
     * @param entity TLYEntity布局节点
     */
    public void loadEntity(TLYEntity entity) {
        if (stateFailedListener == null || viewNodeSelectListener == null) {
            throw new IllegalStateException("The listeners must not be null!");
        }
        ViewNode rootNode = createViewNode(entity);
        if (rootNode == null) {
            stateFailedListener.onFailed("布局载入失败");
            return;
        }
        setRoot(rootNode);
        if (rootNode.entity.children != null) {
            for (TLYEntity child : rootNode.entity.children) {
                loadEntityInternal(child, rootNode);
            }
        }
    }

    private void loadEntityInternal(TLYEntity entity, ViewNode parent) {
        ViewNode viewNode = parent.loadExistingChild(entity);
        if (viewNode == null) {
            stateFailedListener.onFailed("布局节点载入失败：" + TLYOperator.getEntitySimpleClass(entity));
            return;
        }
        if (entity.children != null) {
            for (TLYEntity child : entity.children) {
                loadEntityInternal(child, viewNode);
            }
        }
    }

    private void setRoot(ViewNode node) {
        this.rootEntity = node.entity;
        this.rootViewNode = node;
        View rootView = node.view;
        addView(rootView, 0, new LayoutParams(-1, -1));
        viewNodes.add(node);
        node.applyProperties();
        String className = TLYOperator.getEntitySimpleClass(node.entity);
        if (AUTO_ADJUST_LAYOUT.equals(className)) {
            delegateView.setMovable(true);
        } else {
            delegateView.setMovable(false);
        }
    }

    /**
     * 生成组件名称
     *
     * @param className 组件类名
     * @return 组件名称
     */
    private String genComponentName(String className) {
        int id = 1;
        String name = className + id;
        while (names.contains(name)) {
            id++;
            name = className + id;
        }
        names.add(name);
        return name;
    }

    /**
     * 生成ViewNode对象
     * 如果未找到指定类，则会显示未知组件框
     *
     * @param entity TLY布局节点对象
     * @return ViewNode
     */
    private ViewNode createViewNode(TLYEntity entity) {
        String entityName = TLYOperator.getEntityName(entity);
        if (entityName != null) {
            names.add(entityName);
        }
        ViewNode viewNode = null;
        try {
            Class<?> viewClass = findComponentClass(TLYOperator.getEntityClass(entity));
            Constructor<?> constructor = viewClass.getConstructor(Context.class);
            Object component = constructor.newInstance(context);
            View view = (View) METHOD_GET_VIEW.invoke(component);
            viewNode = new ViewNode(entity, component, view);
        } catch (Exception e) {
            e.printStackTrace();
            try {
                Constructor<?> constructor = UNKNOWN_VIEW.getConstructor(Context.class);
                Object component = constructor.newInstance(context);
                View view = (View) METHOD_GET_VIEW.invoke(component);
                viewNode = new ViewNode(entity, component, view);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return viewNode;
    }

    /**
     * 通过类名直接生成ViewNode
     *
     * @param className 类名
     */
    private ViewNode createViewNode(String className) {
        TLYEntity entity = new TLYEntity();
        TLYClass klass = new TLYClass();
        klass.className = className;
        entity.typeClass = klass;
        return createViewNode(entity);
    }

    @Override
    public void onViewScale(View view, float deltaX, float deltaY) {
        ViewNode node = (ViewNode) view.getTag();
        float newW = view.getWidth() + deltaX;
        float newH = view.getHeight() + deltaY;
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = (int) newW;
        layoutParams.height = (int) newH;
        view.setLayoutParams(layoutParams);
    }

    @Override
    public void onViewScaleEnd(View view) {
        ViewNode node = (ViewNode) view.getTag();
        TLYEntity entity = node.entity;
        double wRatio = view.getWidth() * 1f / ScreenUtils.getScreenWidth(context);
        double hRatio = view.getHeight() * 1f / ScreenUtils.getScreenHeightExcludeNavBarAndStatusBar(context);
        wRatio = Numbers.getDouble(wRatio, 4);
        hRatio = Numbers.getDouble(hRatio, 4);
        TLYOperator.editEntityProperty(entity, PROP_W, wRatio, true);
        TLYOperator.editEntityProperty(entity, PROP_H, hRatio, true);
    }

    public class ViewNode {
        /**
         * TLY节点
         */
        public TLYEntity entity;
        /**
         * 结绳组件对象
         */
        public Object component;
        /**
         * 对应的Android View对象
         */
        public View view;

        public ViewNode(TLYEntity entity, Object component, View view) {
            this.entity = entity;
            this.component = component;
            this.view = view;
            this.view.setTag(this);
            setViewListeners();
        }

        public void setName(String name) {
            if (entity.nameProp != null) {
            names.remove((String) entity.nameProp.propValue.value);
            }
            names.add(name);
            TLYOperator.setEntityName(entity, name);
        }

        public void applyProperties() {
            applySomeDefaultProperties();
            if (entity.properties == null) {
                return;
            }
            for (TLYProperty property : entity.properties) {
                PropertyApplicator applicator = getPropertyApplicator(this, property);
                if (property.isAt) {
                    ViewGroup parent = (ViewGroup) view.getParent();
                    applicator.applyParent(((ViewNode) parent.getTag()).component, component, COMPONENT_CLASS, property);
                } else {
                    applicator.apply(component, property);
                }
            }
        }

        /**
         * 某些组件被添加到布局后需要初始化一些属性，免得在布局中看不见
         */
        private void applySomeDefaultProperties() {
            if (view instanceof TextView) {
                ((TextView) view).setText(TLYOperator.getEntityName(entity));
            } else if (view instanceof AdapterView) {
                Adapter adapter = new DefaultBaseAdapter(context);
                ((AdapterView) view).setAdapter(adapter);
            } else if (view instanceof FrameLayout) {
                ViewGroup.LayoutParams params = view.getLayoutParams();
                params.width = DensityUtils.dipToPx(context, 100);
                params.height = DensityUtils.dipToPx(context, 50);
                view.setLayoutParams(params);
            }
        }

        /**
         * 前移
         */
        public void moveUp() {
            if (entity.isRoot()) {
                stateFailedListener.onFailed("该组件为根布局，无法前移");
                return;
            }
            ViewGroup parent = (ViewGroup) view.getParent();
            int index = parent.indexOfChild(view);
            if (index == 0) {
                stateFailedListener.onFailed("该组件前面没有组件，无法前移");
            } else {
                parent.removeViewAt(index);
                parent.addView(view, index - 1);
                //entity.moveUp();
            }
        }

        /**
         * 后移
         */
        public void moveDown() {
            if (entity.isRoot()) {
                stateFailedListener.onFailed("该组件为根布局，无法后移");
                return;
            }
            ViewGroup parent = (ViewGroup) view.getParent();
            int count = parent.getChildCount();
            int index = parent.indexOfChild(view);
            if (index == count - 1) {
                stateFailedListener.onFailed("该组件后面没有组件，无法后移");
            } else {
                parent.removeViewAt(index);
                parent.addView(view, index + 1);
                //entity.moveDown();
            }
        }

        /**
         * 粘贴节点
         * @param node 节点
         */
        public void paste(ViewNode node) {
            String className = TLYOperator.getEntitySimpleClass(node.entity);
            ViewNode child = createViewNode(className);
            if (child != null) {
                TLYOperator.setEntityName(child.entity, genComponentName(className));
                addChildInternal(child, true);
                if (node.entity.properties == null) {
                    return;
                }
                child.entity.properties = tlyCopier.copyNodes(node.entity.properties, null);
                child.applyProperties();
            }
        }

        /**
         * 删除当前节点
         */
        public void delete() {
            if (entity.isRoot()) {
                stateFailedListener.onFailed("该组件为根布局，无法删除");
                return;
            }
            viewNodes.remove(this);
            names.remove(TLYOperator.getEntityName(entity));
            entity.parent.children.remove(entity);
            ViewGroup parent = (ViewGroup) view.getParent();
            parent.removeView(view);
            view.destroyDrawingCache();
            view = null;
        }

        public void addNewChild(TCViewClassInfo viewClassInfo) {
            ViewNode child = createViewNode(viewClassInfo.name);
            if (child != null) {
                String className = TLYOperator.getEntitySimpleClass(child.entity);
                TLYOperator.setEntityName(child.entity, genComponentName(className));
                /*if ("自适应布局".equals(this.tlyNode.clazz.name)) {
                    TLYProperty widthProp = genProperty("宽度比例", 0.3000, "0.3000");
                    widthProp.isLayoutProvided = true;
                    child.tlyNode.addProperty(widthProp);
                    TLYProperty heightProp = genProperty("高度比例", 0.0700, "0.0700");
                    heightProp.isLayoutProvided = true;
                    child.tlyNode.addProperty(heightProp);
                }*/
                addChildInternal(child, true);
            }
        }

        public ViewNode loadExistingChild(TLYEntity entity) {
            String entityName = TLYOperator.getEntityName(entity);
            if (entityName == null) {
                String className = TLYOperator.getEntitySimpleClass(entity);
                entityName = genComponentName(className);
                TLYOperator.setEntityName(entity, entityName);
            }
            ViewNode child = createViewNode(entity);
            if (child != null) {
                child.entity.parent = this.entity;
                addChildInternal(child, false);
            }
            return child;
        }

        private void addChildInternal(ViewNode child, boolean newAdd) {
            if (view instanceof ViewGroup) {
                //如果是滚动布局中加入多个组件
                if (view instanceof ScrollView || view instanceof HorizontalScrollView) {
                    int judgeSize;
                    if (newAdd) {
                        judgeSize = 0;
                    } else {
                        judgeSize = 1;
                    }
                    if (entity.children != null && entity.children.size() > judgeSize) {
                        stateFailedListener.onFailed("滚动布局中只能加入一个子组件");
                        return;
                    }
                }
                /*//如果是自适应布局中添加布局组件
                if (child.view instanceof ViewGroup
                        && !(child.view instanceof AdapterView)
                        && "自适应布局".equals(tlyNode.clazz.name)) {
                    stateFailedListener.onFailed("自适应布局中不能加入布局组件");
                    return;
                }*/
                try {
                    METHOD_ADD.invoke(component, child.component);
                    viewNodes.add(child);
                    //如果是新增的组件
                    if (newAdd) {
                        this.entity.children.add(child.entity);
                        child.entity.parent = this.entity;
                    }
                    //设置TLY节点组件属性
                    child.applyProperties();
                    if (child.component.getClass() == UNKNOWN_VIEW) {
                        String className = TLYOperator.getEntitySimpleClass(child.entity);
                        METHOD_SET_TEXT.invoke(child.component, className);
                    }
                } catch (InvocationTargetException | IllegalAccessException e) {
                    e.printStackTrace();
                    notifyStateFailed("添加组件失败：" + getErrorMessage(e));
                } catch (IllegalArgumentException e) {
                    e.printStackTrace();
                    notifyStateFailed("添加组件失败：" + getErrorMessage(e));
                }
            } else {
                stateFailedListener.onFailed("只有布局组件中可加入子组件");
            }
        }

        /**
         * 选中当前节点
         */
        public void select() {
            currentNode = this;
            viewNodeSelectListener.onSelect(this);
            delegateView.setEditingView(view);
        }

        private void setViewListeners() {
            view.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                String className = TLYOperator.getEntitySimpleClass(entity);
                if (entity.parent != null
                        && AUTO_ADJUST_LAYOUT.equals(className)
                        && oldBottom - oldTop == 0
                        && oldRight - oldLeft == 0) {
                    double wRatio = (right - left) * 1f / ScreenUtils.getScreenWidth(context);
                    double hRatio = (bottom - top) * 1f / ScreenUtils.getScreenHeightExcludeNavBarAndStatusBar(context);
                    wRatio = Numbers.getDouble(wRatio, 4);
                    hRatio = Numbers.getDouble(hRatio, 4);
                    TLYOperator.editEntityProperty(entity, PROP_W, wRatio, true);
                    TLYOperator.editEntityProperty(entity, PROP_H, hRatio, true);
                }
                delegateView.updateForeground();
                delegateView.updateScaleButton();
                delegateView.invalidate();
            });
            view.setOnTouchListener(new OnTouchListener() {
                private boolean isRoot;
                private boolean isInAutoLayout;
                private boolean isMoved;
                private PointF downPoint = new PointF();
                private PointF viewPoint = new PointF();

                @SuppressLint("ClickableViewAccessibility")
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    float eventX = event.getRawX();
                    float eventY = event.getRawY();
                    TLYEntity parent = entity.parent;
                    if (parent != null) {
                        isRoot = false;
                        isInAutoLayout = AUTO_ADJUST_LAYOUT.equals(TLYOperator.getEntitySimpleClass(parent));
                    } else {
                        isRoot = true;
                    }
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN: {
                            downPoint.set(eventX, eventY);
                            if (!isRoot && isInAutoLayout) {
                                AbsoluteLayout.LayoutParams params = (AbsoluteLayout.LayoutParams) v.getLayoutParams();
                                viewPoint.set(params.x, params.y);
                            }
                            select();
                            break;
                        }
                        case MotionEvent.ACTION_MOVE: {
                            if (!isRoot && isInAutoLayout) {
                                PointF guidePoint = delegateView.updateGuideLine();
                                float newX = eventX - downPoint.x + viewPoint.x;
                                float newY = eventY - downPoint.y + viewPoint.y;
                                if (Math.abs(newX - guidePoint.x) < LayoutEditingDelegateView.GUIDE_ALIGN_LENGTH) {
                                    newX = guidePoint.x;
                                }
                                if (Math.abs(newY - guidePoint.y) < LayoutEditingDelegateView.GUIDE_ALIGN_LENGTH) {
                                    newY = guidePoint.y;
                                }
                                AbsoluteLayout.LayoutParams params = (AbsoluteLayout.LayoutParams) v.getLayoutParams();
                                params.x = (int) newX;
                                params.y = (int) newY;
                                v.setLayoutParams(params);
                                delegateView.updateForeground();
                                delegateView.updateScaleButton();
                                delegateView.invalidate();
                                isMoved = true;
                            }
                            break;
                        }
                        case MotionEvent.ACTION_UP: {
                            if (!isRoot && isInAutoLayout && isMoved) {
                                AbsoluteLayout.LayoutParams params = (AbsoluteLayout.LayoutParams) v.getLayoutParams();
                                float newX = params.x;
                                float newY = params.y;
                                double xPercentage = newX / ScreenUtils.getScreenWidth(context);
                                double yPercentage = newY / ScreenUtils.getScreenHeightExcludeNavBarAndStatusBar(context);
                                xPercentage = Numbers.getDouble(xPercentage, 4);
                                yPercentage = Numbers.getDouble(yPercentage, 4);
                                TLYOperator.editEntityProperty(entity, PROP_X, xPercentage, true);
                                TLYOperator.editEntityProperty(entity, PROP_Y, yPercentage, true);
                                delegateView.cancelGuideLine();
                            }
                            isMoved = false;
                            break;
                        }
                    }
                    return true;
                }
            });
        }
    }

    public void setOnStateFailedListener(OnStateFailedListener stateFailedListener) {
        this.stateFailedListener = stateFailedListener;
    }

    private void notifyStateFailed(String message) {
        if (stateFailedListener != null) {
            stateFailedListener.onFailed(message);
        }
    }

    private String getErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "未知错误";
        }
        Throwable cause = throwable instanceof InvocationTargetException
                ? ((InvocationTargetException) throwable).getTargetException()
                : throwable;
        String message = cause.getMessage();
        return message == null || message.isEmpty() ? cause.getClass().getSimpleName() : message;
    }

    public void setOnViewNodeSelectListener(OnViewNodeSelectListener viewNodeSelectListener) {
        this.viewNodeSelectListener = viewNodeSelectListener;
    }

    /**
     * 视图节点单击监听器
     */
    public interface OnViewNodeSelectListener {
        /**
         * 被单击
         */
        void onSelect(ViewNode viewNode);
    }

    /**
     * 状态失败监听器
     */
    public interface OnStateFailedListener {
        /**
         * 产生失败信息
         */
        void onFailed(String message);
    }
}
