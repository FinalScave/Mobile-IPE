package com.rapid.api.component.widget.window;

import com.google.gson.annotations.SerializedName;

public class WindowState {
    public final static String URL = "url";
    public final static String CHANNEL = "channel";

    @SerializedName(URL)
    public String url;

    @SerializedName(CHANNEL)
    public String channel;
}
