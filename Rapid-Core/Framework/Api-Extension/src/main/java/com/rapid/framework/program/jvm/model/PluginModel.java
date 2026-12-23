package com.rapid.framework.program.jvm.model;

import com.rapid.framework.annotation.Property;
import com.rapid.framework.annotation.ReadOnly;
import com.rapid.framework.program.ProgramEngine;
import com.rapid.framework.program.model.ProgramModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;

/**
 * 插件信息模型类
 */
public final class PluginModel extends ProgramModel {
    public final static String EXTENSION = "extension";
    public final static String OPEN_POINTS = "open";
    public final static String FILE_NAME = "file";
    public final static String POINT_NAME = "point";
    public final static String POINT_CLASS = "class";
    public final static String POINT_NAME_APPLICATION = "application";
    public final static String NATIVE_LIB_DIR = "lib";

    /**
     * 扩展信息
     */
    @Property
    @ReadOnly
    protected Extension extension;
    /**
     * 开放信息
     */
    @Property
    @ReadOnly
    protected OpenPoints openPoints;
    /**
     * 插件文件名
     */
    @Property
    @ReadOnly
    protected String filename;

    public PluginModel() {
        super(ProgramEngine.PLUGIN);
    }

    public Extension getExtension() {
        return extension;
    }

    public OpenPoints getOpenPoints() {
        return openPoints;
    }

    public String getFileName() {
        return filename;
    }

    public void setFileName(String filename) {
        if (this.filename != null) {
            throw new IllegalStateException("Cannot set filename again");
        }
        this.filename = filename;
    }

    @Override
    public void readJSON(JSONObject root) throws Exception {
        super.readJSON(root);
        //读取插件扩展点
        JSONArray extArray = root.getJSONArray(PluginModel.EXTENSION);
        PluginModel.Point[] points = new PluginModel.Point[extArray.length()];
        for (int i = 0; i < extArray.length(); i++) {
            JSONObject pointObj = extArray.getJSONObject(i);
            PluginModel.Point point = new PluginModel.Point();
            point.name = pointObj.getString(PluginModel.POINT_NAME);
            point.data = pointObj;
            points[i] = point;
        }
        this.extension = new PluginModel.Extension();
        this.extension.points = points;
        //读取插件开放的扩展点
        JSONArray openArray = root.optJSONArray(PluginModel.OPEN_POINTS);
        if (openArray != null) {
            PluginModel.OpenPointInfo[] pointInfo = new PluginModel.OpenPointInfo[openArray.length()];
            for (int i = 0; i < openArray.length(); i++) {
                PluginModel.OpenPointInfo info = new PluginModel.OpenPointInfo();
                JSONObject pointObj = openArray.getJSONObject(i);
                info.name = pointObj.getString(PluginModel.POINT_NAME);
                info.point = pointObj.getString(PluginModel.POINT_CLASS);
                pointInfo[i] = info;
            }
            this.openPoints = new PluginModel.OpenPoints();
            this.openPoints.points = pointInfo;
        }
        //读取插件包文件名称
        this.filename = root.optString(PluginModel.FILE_NAME, null);
    }

    /**
     * 插件实现的扩展信息
     */
    public static final class Extension {
        /**
         * 所有扩展点
         */
        public Point[] points;

        public Point getPoint(String name) {
            for (Point point : points) {
                if (name.equals(point.name)) {
                    return point;
                }
            }
            return null;
        }

        public boolean hasPoint(String name) {
            return getPoint(name) != null;
        }
    }

    /**
     * 实现扩展点的配置信息
     */
    public static final class Point {
        /**
         * 扩展点名称
         */
        public String name;
        /**
         * 属性表
         */
        public JSONObject data;
    }

    /**
     * 插件开放的扩展点信息集
     */
    public static final class OpenPoints {
        public OpenPointInfo[] points;
    }

    /**
     * 插件开放的扩展点信息
     */
    public static final class OpenPointInfo {
        /**
         * 扩展点名称
         */
        public String name;
        /**
         * 激活器类名
         */
        public String point;
    }
}
