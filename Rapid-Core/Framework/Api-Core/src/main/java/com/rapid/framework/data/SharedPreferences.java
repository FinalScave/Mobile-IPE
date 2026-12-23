package com.rapid.framework.data;

import org.json.JSONArray;
import org.json.JSONObject;

public interface SharedPreferences {

    /**
     * 获取JSON对象，获取失败则返回null
     *
     * @param key 属性名
     * @return 返回对应JSON对象
     */
    JSONObject getJSONObject(String key);

    /**
     * 设置JSON对象内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putJSONObject(String key, JSONObject value);

    /**
     * 获取JSON数组，获取失败则返回null
     *
     * @param key 属性名
     * @return 返回对应JSON数组
     */
    JSONArray getJSONArray(String key);

    /**
     * 设置JSON数组内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putJSONArray(String key, JSONArray value);

    /**
     * 获取字符串内容，获取失败则返回null
     *
     * @param key 属性名
     * @return 返回对应属性值字符串
     */
    String getString(String key);

    /**
     * 获取字符串内容，获取失败则返回null
     *
     * @param key 属性名
     * @param defaultValue 获取失败情况下返回的默认值
     * @return 返回对应属性值字符串
     */
    String getString(String key, String defaultValue);

    /**
     * 设置字符串属性内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putString(String key, String value);

    /**
     * 获取逻辑值内容
     *
     * @param key          属性名
     * @param defaultValue 获取失败情况下返回的默认值
     * @return 返回对应属性逻辑值
     */
    boolean getBoolean(String key, boolean defaultValue);

    /**
     * 设置逻辑值属性内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putBoolean(String key, boolean value);

    /**
     * 获取整数值内容
     *
     * @param key          属性名
     * @param defaultValue 获取失败情况下返回的默认值
     * @return 返回对应属性整数值
     */
    int getInt(String key, int defaultValue);

    /**
     * 设置整数值属性内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putInt(String key, int value);

    /**
     * 获取小数值内容
     *
     * @param key          属性名
     * @param defaultValue 获取失败情况下返回的默认值
     * @return 返回对应属性小数值
     */
    double getDouble(String key, double defaultValue);

    /**
     * 设置小数值属性内容
     *
     * @param key   属性名
     * @param value 属性值
     * @return 返回是否成功
     */
    boolean putDouble(String key, double value);

    /**
     * 移除指定设置项
     *
     * @param key 键名
     * @return 返回是否移除成功
     */
    boolean remove(String key);

    /**
     * 提交所作出的内容修改
     *
     * @return 返回是否成功
     */
    boolean commit();
}
