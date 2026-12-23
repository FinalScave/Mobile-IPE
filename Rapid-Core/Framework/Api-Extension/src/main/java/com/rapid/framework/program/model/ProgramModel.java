package com.rapid.framework.program.model;

import com.rapid.framework.annotation.Property;
import com.rapid.framework.annotation.ReadOnly;
import com.rapid.framework.program.ProgramEngine;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;

public class ProgramModel {
    public final static String ID = "id";
    public final static String NAME = "name";
    public final static String ENGINE = "engine";
    public final static String DESCRIPTION = "description";
    public final static String VERSION_CODE = "versionCode";
    public final static String VERSION_NAME = "versionName";
    public final static String MIN_VERSION = "minSupport";
    public final static String VENDOR = "vendor";
    public final static String VENDOR_NAME = "name";
    public final static String VENDOR_URL = "url";
    public final static String VENDOR_EMAIL = "email";
    public final static String VENDOR_QQ = "qq";
    public final static String PARENT = "parent";
    public final static String REQUIRE = "require";
    public final static String ENABLED = "enabled";
    public final static String ENTRY_META = "META-INF/program.json";
    public final static String FILE_PROPERTY = "program.json";

    /**
     * 微程序ID
     */
    @Property
    @ReadOnly
    protected String id;
    /**
     * 微程序名称
     */
    @Property
    @ReadOnly
    protected String name;
    /**
     * 微程序引擎
     */
    @Property
    @ReadOnly
    protected ProgramEngine engine;
    /**
     * 微程序介绍、备注
     */
    @Property
    @ReadOnly
    protected String description;
    /**
     * 版本号
     */
    @Property
    @ReadOnly
    protected int versionCode;
    /**
     * 版本名称
     */
    @Property
    @ReadOnly
    protected String versionName;
    /**
     * 最低支持版本
     */
    @Property
    @ReadOnly
    protected int minSupport;
    /**
     * 贡献者信息
     */
    @Property
    @ReadOnly
    protected Vendor vendor;
    /**
     * 父组件程序
     */
    @Property
    @ReadOnly
    protected String parent;
    /**
     * 要求先加载的微程序
     */
    @Property
    @ReadOnly
    protected String[] requires;
    /**
     * 微程序是否启用
     */
    @Property
    protected boolean enabled;
    /**
     * 所处目录
     */
    @Property
    @ReadOnly
    protected File programDir;

    public ProgramModel(ProgramEngine engine) {
        this.engine = engine;
    }

    public ProgramModel(ProgramEngine engine, File programDir) {
        this.engine = engine;
        this.programDir = programDir;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ProgramEngine getEngine() {
        return engine;
    }

    public String getDescription() {
        return description;
    }

    public int getVersionCode() {
        return versionCode;
    }

    public String getVersionName() {
        return versionName;
    }

    public int getMinSupport() {
        return minSupport;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public String getParent() {
        return parent;
    }

    public String[] getRequires() {
        return requires;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public File getProgramDir() {
        return programDir;
    }

    public void setProgramDir(File programDir) {
        if (this.programDir != null) {
            throw new IllegalArgumentException("Cannot set programDir again");
        }
        this.programDir = programDir;
    }

    public void readJSONString(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        readJSON(root);
    }

    public void readJSON(JSONObject root) throws Exception {
        //读取基础信息
        this.id = root.getString(ProgramModel.ID);
        this.name = root.getString(ProgramModel.NAME);
        this.description = root.optString(ProgramModel.DESCRIPTION);
        this.versionCode = root.optInt(ProgramModel.VERSION_CODE, 1);
        this.versionName = root.optString(ProgramModel.VERSION_NAME, "1.0");
        this.minSupport = root.optInt(ProgramModel.MIN_VERSION, 1);
        //读取贡献者信息
        if (root.has(ProgramModel.VENDOR)) {
            JSONObject vendorObj = root.getJSONObject(ProgramModel.VENDOR);
            ProgramModel.Vendor vendor = new ProgramModel.Vendor();
            vendor.name = vendorObj.optString(ProgramModel.VENDOR_NAME, "Null");
            vendor.url = vendorObj.optString(ProgramModel.VENDOR_URL, null);
            vendor.email = vendorObj.optString(ProgramModel.VENDOR_EMAIL, null);
            vendor.qq = vendorObj.optString(ProgramModel.VENDOR_QQ, null);
            this.vendor = vendor;
        }
        //读取父组件程序
        this.parent = root.optString(ProgramModel.PARENT, null);
        //读取要先加载的微程序
        JSONArray array = root.optJSONArray(ProgramModel.REQUIRE);
        if (array != null) {
            this.requires = new String[array.length()];
            for (int i = 0; i < array.length(); i++) {
                this.requires[i] = array.getString(i);
            }
        }
        //读取微程序是否可用
        this.enabled = root.optBoolean(ProgramModel.ENABLED, true);
    }

    /**
     * 贡献者信息
     */
    public static final class Vendor {
        public String name;
        public String url;
        public String email;
        public String qq;
    }
}
