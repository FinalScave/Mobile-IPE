package studio.java.base.lang.java.compiler.file;

import com.rapid.framework.vfs.VirtualFile;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.NestingKind;
import org.openjdk.javax.tools.JavaFileObject;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.net.URI;

import studio.java.base.lang.java.engine.definition.JavaDefinitionProvider;

/**
 * class文件对象类
 * @author Scave
 */
public class ClassFileObject implements JavaFileObject {

    final VirtualFile virtualFile;

    final long modified;

    public ClassFileObject(VirtualFile virtualFile) {
        this(virtualFile, System.currentTimeMillis());
    }

    public ClassFileObject(VirtualFile virtualFile, long modified) {
        if (!JavaFileStore.isClassFile(virtualFile)) throw new RuntimeException(virtualFile + " is not a class source");
        this.virtualFile = virtualFile;
        this.modified = modified;
    }

    @Override
    public boolean equals(Object other) {
        if (other.getClass() != ClassFileObject.class) return false;
        ClassFileObject that = (ClassFileObject) other;
        return this.virtualFile.equals(that.virtualFile);
    }

    @Override
    public int hashCode() {
        return this.virtualFile.hashCode();
    }

    @Override
    public Kind getKind() {
        String name = getName();
        return kindFromExtension(name);
    }

    private static Kind kindFromExtension(String name) {
        for (Kind candidate : Kind.values()) {
            if (name.endsWith(candidate.extension)) {
                return candidate;
            }
        }
        return null;
    }

    @Override
    public boolean isNameCompatible(String simpleName, Kind kind) {
        return getName().equals(simpleName + kind.extension);
    }

    @Override
    public NestingKind getNestingKind() {
        return null;
    }

    @Override
    public Modifier getAccessLevel() {
        return null;
    }

    @Override
    public URI toUri() {
        return virtualFile.asURI();
    }

    @Override
    public String getName() {
        String name = virtualFile.getName();
        name = name.replace(".class", ".java");
        return name;
    }

    @Override
    public InputStream openInputStream() {
        String text = JavaDefinitionProvider.classTextMap.get(virtualFile);
        if (text == null) {
            throw new UnsupportedOperationException();
        }
        byte[] bytes = text.getBytes();
        ByteArrayInputStream stream = new ByteArrayInputStream(bytes);
        return stream;
    }

    @Override
    public OutputStream openOutputStream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Reader openReader(boolean ignoreEncodingErrors) {
        String text = JavaDefinitionProvider.classTextMap.get(virtualFile);
        if (text == null) {
            throw new UnsupportedOperationException();
        }
        return new StringReader(text);
    }

    @Override
    public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        String text = JavaDefinitionProvider.classTextMap.get(virtualFile);
        if (text == null) {
            throw new UnsupportedOperationException();
        }
        return text;
    }

    @Override
    public Writer openWriter() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastModified() {
        return modified;
    }

    @Override
    public boolean delete() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        return "";
    }
}
