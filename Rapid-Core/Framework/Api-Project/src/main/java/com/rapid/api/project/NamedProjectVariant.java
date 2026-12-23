package com.rapid.api.project;

public class NamedProjectVariant implements ProjectVariant {
    private final String name;

    public NamedProjectVariant(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
