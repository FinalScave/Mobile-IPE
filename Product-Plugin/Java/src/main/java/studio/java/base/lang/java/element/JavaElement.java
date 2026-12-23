package studio.java.base.lang.java.element;

import com.rapid.api.lang.engine.element.Element;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;

public abstract class JavaElement implements Element {

    public VirtualFile virtualFile;
    public Range range;
    public CharSequence text;
    public JavaElement parent;

    @Override
    public VirtualFile getEnclosingFile() {
        return virtualFile;
    }

    @Override
    public Range getRange() {
        return range;
    }

    @Override
    public CharSequence getText() {
        return text;
    }

    @Override
    public JavaElement getParent() {
        return parent;
    }
}
