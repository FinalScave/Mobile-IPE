package com.rapid.api.project.structure;

/**
 * project.json过滤器
 * @author Scave
 */
public class ProjectJSONFilter implements PSObjectFilter {
    @Override
    public boolean test(PSObject psObject) {
        String name = psObject.getName();
        return !"project.json".equals(name);
    }
}
