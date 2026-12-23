package studio.java.console.project.builder;

import com.rapid.api.project.builder.AbstractTarget;
import com.rapid.api.project.file.FileTreeElement;

import java.util.ArrayList;
import java.util.List;

public class JavaResPackageTarget extends AbstractTarget {
    public final static String ID = "JavaResPackage";
    private List<FileTreeElement> elements = new ArrayList<>();

    public List<FileTreeElement> getJavaResFiles() {
        return elements;
    }

    public void addElement(FileTreeElement element) {
        elements.add(element);
    }

    @Override
    public String getId() {
        return ID;
    }
}
