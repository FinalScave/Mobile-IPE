package com.qiplat.develop.framework.project.model;

public class ProjectProperty {
    public String name;
    public int kind;
    public String type;
    public String typeId;

    public ProjectProperty() {
    }

    public ProjectProperty(String name, int kind, String type, String typeId) {
        this.name = name;
        this.kind = kind;
        this.type = type;
        this.typeId = typeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getKind() {
        return kind;
    }

    public void setKind(int kind) {
        this.kind = kind;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTypeId() {
        return typeId;
    }

    public void setTypeId(String typeId) {
        this.typeId = typeId;
    }


}
