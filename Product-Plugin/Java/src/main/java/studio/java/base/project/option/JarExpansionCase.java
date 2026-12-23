package studio.java.base.project.option;

import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.api.project.structure.PSZipEntry;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSObject;
import com.rapid.framework.vfs.jar.JarVirtualFileSystem;
import com.rapid.framework.vfs.zip.ZipVirtualFile;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Function;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Jar包展开动作
 * @author Scave
 */
public class JarExpansionCase implements PSObjectExpansionCase {

    @Override
    public boolean sortChildren() {
        return true;
    }

    @Override
    public boolean useCache() {
        return true;
    }

    @Override
    public List<? extends PSObject> getChildren(PSObject psObject, List<PSObjectFilter> filters) {
        if (!(psObject instanceof PSFile)) {
            return null;
        }
        String zipPath = psObject.getVirtualFile().getPath();
        try {
            List<ZipVirtualFile> zipVirtualFiles = JarVirtualFileSystem.getInstance().listRoots(zipPath);
            return CollectionUtils.convert(zipVirtualFiles, PSZipEntry::new);
        } catch (IOException ignore) {
        }
        return null;
    }
}
