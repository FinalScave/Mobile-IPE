package cn.tiecode.foundation.project;

import com.rapid.util.file.FileUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cn.tiecode.android.project.TiecodeAppProjectManager;

/**
 * 绳包model
 * @author Scave
 */
public class TieLibrary {
    public File file;
    /**
     * 绳包名称
     */
    public String name;
    /**
     * 绳包描述
     */
    public String description;
    /**
     * 适用工程类型ID
     */
    public String project;
    /**
     * 绳包版本名称
     */
    public String version;
    /**
     * 绳包作者
     */
    public String author;
    /**
     * 联系方式
     */
    public String contact;
    /**
     * 依赖的其他绳包
     */
    public List<String> dependencies;

    public JSONObject toJSONObject() throws JSONException {
        JSONObject object = new JSONObject();
        object.put(TieLibKeys.LIB_NAME, name);
        object.put(TieLibKeys.LIB_DESC, description);
        object.put(TieLibKeys.LIB_PROJECT_IDENTIFIER, project);
        object.put(TieLibKeys.LIB_VERSION, version);
        object.put(TieLibKeys.LIB_AUTHOR, author);
        object.put(TieLibKeys.LIB_CONTACT, contact);
        if (dependencies != null) {
            JSONArray array = new JSONArray();
            for (String dependency : dependencies) {
                array.put(dependency);
            }
            object.put(TieLibKeys.LIB_DEPENDENCIES, array);
        }
        return object;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, version, author, contact);
    }

    public static TieLibrary readFromDir(File dir) throws IOException, JSONException {
        String text = FileUtils.readFile(new File(dir, TieLibKeys.LIB_PROPERTY_FILE));
        TieLibrary library = readFromJSON(text);
        library.file = dir;
        return library;
    }

    public static TieLibrary readFromJSON(String jsonString) throws JSONException {
        TieLibrary library = new TieLibrary();
        JSONObject object = new JSONObject(jsonString);
        library.name = object.getString(TieLibKeys.LIB_NAME);
        library.version = object.getString(TieLibKeys.LIB_VERSION);
        library.description = object.getString(TieLibKeys.LIB_DESC);
        library.project = object.optString(TieLibKeys.LIB_PROJECT_IDENTIFIER, TiecodeAppProjectManager.ID);
        library.author = object.getString(TieLibKeys.LIB_AUTHOR);
        library.contact = object.getString(TieLibKeys.LIB_CONTACT);
        if (object.has(TieLibKeys.LIB_DEPENDENCIES)) {
            List<String> dependencies = new ArrayList<>();
            JSONArray array = object.getJSONArray(TieLibKeys.LIB_DEPENDENCIES);
            for (int i = 0; i < array.length(); i++) {
                dependencies.add(array.getString(i));
            }
            library.dependencies = dependencies;
        }
        return library;
    }
}
