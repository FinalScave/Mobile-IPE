package studio.java.base.lang.java.compiler.file;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.NestingKind;
import org.openjdk.javax.tools.JavaFileObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.net.URI;

/**
 * 源文件对象类
 * @author Scave
 */
public class SourceFileObject implements JavaFileObject {

    /**
     * .java代码文件
     */
    public final File file;
    final String contents;
    /**
     * 修改时间
     */
    final long modified;

    public SourceFileObject(File file) {
        this(file, null, System.currentTimeMillis());
    }

    public SourceFileObject(File file, String contents, long modified) {
        if (!JavaFileStore.isJavaFile(file)) throw new RuntimeException(file + " is not a java source");
        this.file = file;
        this.contents = contents;
        this.modified = modified;
    }



    @Override
    public boolean equals(Object other) {
        if (other.getClass() != SourceFileObject.class) return false;
        SourceFileObject that = (SourceFileObject) other;
        return this.file.equals(that.file);
    }

    @Override
    public int hashCode() {
        return this.file.hashCode();
    }

    @Override
    public Kind getKind() {
        String name = file.getName();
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
        return file.getName().equals(simpleName + kind.extension);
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
        return file.toURI();
    }

    @Override
    public String getName() {
        return file.toString();
    }

    @Override
    public InputStream openInputStream() {
        if (contents != null) {
            byte[] bytes = contents.getBytes();
            return new ByteArrayInputStream(bytes);
        }
        return JavaFileStore.inputStream(file);
    }

    @Override
    public OutputStream openOutputStream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Reader openReader(boolean ignoreEncodingErrors) {
        if (contents != null) {
            return new StringReader(contents);
        }
        return JavaFileStore.bufferedReader(file);
    }

    @Override
    public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        if (contents != null) {
            return contents;
        }
        return JavaFileStore.contents(file);
    }

    @Override
    public Writer openWriter() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastModified() {
        return JavaFileStore.modified(file);
    }

    @Override
    public boolean delete() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        return file.toString();
    }
}
