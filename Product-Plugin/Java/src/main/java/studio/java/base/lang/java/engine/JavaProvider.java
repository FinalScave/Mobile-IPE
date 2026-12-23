package studio.java.base.lang.java.engine;

import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;

public abstract class JavaProvider {
    protected JavaLanguageContext context;

    public JavaProvider(JavaLanguageContext context) {
        this.context = context;
    }

    protected static boolean isLocalFile(VirtualFile virtualFile) {
        return virtualFile instanceof LocalVirtualFile;
    }
}
