package com.rapid.api.project.toolchain.android.proguard;

import java.util.ArrayList;
import java.util.List;

public class ProguardParams {
    /**
     * -include 参数
     */
    public List<String> includes = new ArrayList<>();
    /**
     * -injars 参数
     */
    public List<String> injars = new ArrayList<>();
    /**
     * -libraryjars 参数
     */
    public List<String> libraryjars = new ArrayList<>();
    /**
     * -outjars
     */
    public String outjarsPath;
    /**
     * -printseeds
     */
    public String printseeds;
    /**
     * -printusage
     */
    public String printusage;
    /**
     * -printmapping
     */
    public String printmapping;
    public String command;
}
