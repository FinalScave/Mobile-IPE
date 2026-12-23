package cn.tiecode.api.tool;

import com.rapid.api.project.Project;
import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Property;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;

public interface TiecodeSdk extends Tool, Installable {
    File getAndroidBaseLibDir();

    Property<File> androidLayoutDex();

    File getHtmlBaseLibDir();

    void checkProjectBaseLib(Project project) throws IOException, JSONException;
}
