package studio.java.api.project.dependency;

public enum DependencyScope {
    IMPLEMENTATION("implementation"),
    COMPILE("compile"),
    COMPILE_ONLY("compileOnly"),
    API("api"),
    RUNTIME("runtime"),
    TEST("test"),
    SYSTEM("system"),
    PROVIDED("provided");
    private String scope;

    DependencyScope(String scope) {
        this.scope = scope;
    }

    public String getScope() {
        return this.scope;
    }

    public static DependencyScope fromCamelCaseName(String name) {
        switch (name) {
            case "implementation":
                return IMPLEMENTATION;
            case "api":
                return API;
            case "compileOnly":
                return COMPILE_ONLY;
            case "compile":
                return COMPILE;
            case "runtime":
                return RUNTIME;
            case "test":
                return TEST;
            case "system":
                return SYSTEM;
            case "provided":
                return PROVIDED;
        }
        throw new IllegalArgumentException("can not find target scope: " + name);
    }
}
