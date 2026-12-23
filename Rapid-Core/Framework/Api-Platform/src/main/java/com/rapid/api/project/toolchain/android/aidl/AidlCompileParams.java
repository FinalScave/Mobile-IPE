package com.rapid.api.project.toolchain.android.aidl;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AidlCompileParams {
    /**
     * framework.aidl路径
     */
    public String frameworkPath;
    /**
     * 参与编译的AIDL文件
     */
    public List<File> aidlFiles = new ArrayList<>();
    /**
     * -o后衔接的参数
     * -o<FOLDER> 生成文件的基本输出文件夹
     */
    public String genDir;
    /**
     * -I后衔接的参数
     * -I<DIR> 导入语句的搜索路径
     */
    public List<File> imports = new ArrayList<>();
    /**
     * 自定义编译命令(将放在命令的最后)
     */
    public String command = "";
}
