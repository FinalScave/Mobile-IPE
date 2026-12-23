package ${packageName};

public class ${className} {
    private static ${className} INSTANCE;
    
    private ${className}() {
    }
    
    public static ${className} getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ${className}();
        }
        return INSTANCE;
    }
    
}