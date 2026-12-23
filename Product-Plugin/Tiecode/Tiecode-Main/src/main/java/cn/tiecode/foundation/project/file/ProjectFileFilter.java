package cn.tiecode.foundation.project.file;

import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.api.project.structure.PSObject;

/**
 * 过滤lib.json和以.开头的隐藏文件
 * @author Scave
 */
public class ProjectFileFilter implements PSObjectFilter {
    @Override
    public boolean test(PSObject psObject) {
        String name = psObject.getName();
        return !"lib.json".equals(name) && !name.startsWith(".");
    }
}
