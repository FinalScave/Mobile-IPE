package studio.java.base.project.file;

import com.rapid.framework.vfs.ReadOnlyVirtualFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import studio.java.base.lang.java.engine.definition.JavaDefinitionProvider;

public class JavaClassVirtualFile extends ReadOnlyVirtualFile {
    private final String name;

    public JavaClassVirtualFile(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        String text = JavaDefinitionProvider.classTextMap.get(this);
        if (text == null) {
            throw new IOException("Cannot open InputStream for: " + this);
        }
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public URI asURI() {
        return null;
    }
}
