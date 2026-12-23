package studio.java.base.lang.java.compiler;

import org.openjdk.javax.tools.JavaFileObject;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface CompilerService {
    Set<String> imports();

    List<String> publicTopLevelTypes();

    File findTypeDeclaration(String className);

    File[] findTypeReferences(String className);

    File[] findMemberReferences(String className, String memberName);

    Iterable<File> search(String query);

    ParseTask parse(File file);

    ParseTask parse(JavaFileObject file);

    CompileTask compile(File... files);

    CompileTask compileAll(Collection<File> files);

    CompileTask compile(Collection<? extends JavaFileObject> sources);

    CompileBatch getCachedCompile();

    File NOT_FOUND = new File("");
}
