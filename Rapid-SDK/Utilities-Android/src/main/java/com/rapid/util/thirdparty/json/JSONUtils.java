package com.rapid.util.thirdparty.json;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.rapid.util.function.Consumer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.List;

/**
 * JSON工具类
 *
 * @author Scave
 */
public final class JSONUtils {
    public static <T> T parseObject(String json, Class<T> clazz) {
        return JSON.parseObject(json, clazz);
    }

    public static <T> T parseObject(String json, TypeReference<T> reference) {
        return JSON.parseObject(json, reference.type);
    }

    public static <T> T parseObject(String json, Type type) {
        return JSON.parseObject(json, type);
    }

    public static <T> T parseObject(JSONObject object, Class<T> clazz) {
        return JSON.parseObject(object.toString(), clazz);
    }

    public static <T> T parseObject(JSONObject object, TypeReference<T> reference) {
        return JSON.parseObject(object.toString(), reference.type);
    }

    public static <T> T parseObject(JSONObject object, Type type) {
        return JSON.parseObject(object.toString(), type);
    }

    public static <T> List<T> parseArray(String json, Class<T> clazz) {
        return JSON.parseArray(json, clazz);
    }

    public static List<Object> parseArray(String json, Type[] types) {
        return JSON.parseArray(json, types);
    }

    public static <T> List<T> parseArray(JSONArray array, Class<T> clazz) {
        return JSON.parseArray(array.toString(), clazz);
    }

    public static List<Object> parseArray(JSONArray array, Type[] types) {
        return JSON.parseArray(array.toString(), types);
    }

    public static JSONObject toJSONObject(Object obj) {
        try {
            return new JSONObject(toJSONString(obj));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JSONObject toJSONObject(Object obj, boolean format) {
        try {
            return new JSONObject(toJSONString(obj));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String toJSONString(Object obj) {
        return JSON.toJSONString(obj);
    }

    public static String toJSONString(Object obj, boolean format) {
        if (!format)
            return JSON.toJSONString(obj);
        else
            return JSON.toJSONString(obj, JSONWriter.Feature.PrettyFormat);
    }

    public static void forEachString(JSONArray array, Consumer<String> consumer) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            String string = array.getString(i);
            consumer.accept(string);
        }
    }
}
