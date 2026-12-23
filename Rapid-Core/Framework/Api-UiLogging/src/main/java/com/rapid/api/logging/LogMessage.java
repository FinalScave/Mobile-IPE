package com.rapid.api.logging;

public interface LogMessage {

    int INFO = 0;
    int WARNING = 1;
    int ERROR = 2;
    int DEBUG = 3;
    int ASSERT = 4;

    String getName();

    void setName(String name);

    String getInfo();

    void setInfo(String info);

    String getDate();

    void setDate(String date);

    String getTime();

    void setTime(String time);

    String getPID();

    void setPID(String PID);

    String getTID();

    void setTID(String TID);

    int getKind();

    void setKind(int kind);

    String getTypeName();
}
