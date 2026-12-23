package com.rapid.api.logging;

import org.json.JSONException;
import org.json.JSONObject;

public abstract class AbstractDiagnostic<S> implements Diagnostic<S> {
    protected int kind;
    protected S source;
    protected String name;
    protected int lineNumber;
    protected int columnNumber;
    protected String code;
    protected String message;

    public AbstractDiagnostic() {
    }

    public AbstractDiagnostic(String message) {
        this.message = message;
    }

    public AbstractDiagnostic(AbstractDiagnostic<S> obj) {
        this.name = obj.getName();
        this.code = obj.getCode();
        this.source = obj.getSource();
        this.kind = obj.getKind();

        this.lineNumber = obj.getLineNumber();
        this.columnNumber = obj.getColumnNumber();

        this.message = obj.getMessage();
    }

    @Override
    public int getKind() {
        return kind;
    }

    @Override
    public S getSource() {
        return source;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public int getColumnNumber() {
        return columnNumber;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setSource(S source) {
        this.source = source;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setKind(int kind) {
        this.kind = kind;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    @Override
    public String toString() {
        JSONObject object = new JSONObject();
        try {
            object.put("Source", source == null ? "Null" : source);
            object.put("Name", name == null ? "Null" : name);
            object.put("Kind", kind);
            object.put("Message", message == null ? "Null" : message);
            object.put("Line", lineNumber);
            object.put("Column", columnNumber);
            return "Diagnostic: " + object.toString(3);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return "Diagnostic: " + source + "[Line = " + getLineNumber() + ",Column = " + getColumnNumber() + "]";
    }
}
