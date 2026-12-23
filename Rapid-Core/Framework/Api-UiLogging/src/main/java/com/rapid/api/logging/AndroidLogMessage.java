package com.rapid.api.logging;

/**
 * 日志信息实体类
 * @author Scave
 */
public class AndroidLogMessage implements LogMessage {

    private String name;
    private String info;
    private String date;
    private String time;
    private String PID;
    private String TID;
    private int type = INFO;

    public AndroidLogMessage() {
    }

    public AndroidLogMessage(String info) {
        this.info = info;
    }

    public AndroidLogMessage(String info, int type) {
        this.info = info;
        this.type = type;
    }

    public AndroidLogMessage(String name, String info, String date, String time) {
        this.name = name;
        this.info = info;
        this.date = date;
        this.time = time;
    }

    public AndroidLogMessage(String name, String info, String date, String time, int type) {
        this.name = name;
        this.info = info;
        this.date = date;
        this.time = time;
        this.type = type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getInfo() {
        return info;
    }

    @Override
    public void setInfo(String info) {
        this.info = info;
    }

    @Override
    public String getDate() {
        return date;
    }

    @Override
    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String getTime() {
        return time;
    }

    @Override
    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public String getPID() {
        return PID;
    }

    @Override
    public void setPID(String PID) {
        this.PID = PID;
    }

    @Override
    public String getTID() {
        return TID;
    }

    @Override
    public void setTID(String TID) {
        this.TID = TID;
    }

    @Override
    public int getKind() {
        return type;
    }

    @Override
    public void setKind(int kind) {
        this.type = kind;
    }

    @Override
    public String getTypeName() {
        switch (type) {
            case WARNING:
                return "W";
            case ERROR:
                return "E";
            case DEBUG:
                return "D";
            case ASSERT:
                return "A";
            default:
                return "I";
        }
    }

    @Override
    public String toString() {
        if (name == null) {
            return info;
        }
        return time + " " +
                getTypeName() + '/' +
                name + " " +
                info +
                System.lineSeparator();
    }
}
