package cn.tiecode.foundation.project.file;

import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.api.project.structure.PSObject;

/**
 * 将在工程目录的绳包目录过滤掉
 */
public class TiecodeLibInProjectDirFilter implements PSObjectFilter {
    @Override
    public boolean test(PSObject psObject) {
        return !("绳包".equals(psObject.getName()) && psObject.isDirectory());
    }
}
