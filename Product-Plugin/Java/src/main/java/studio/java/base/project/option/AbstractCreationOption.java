package studio.java.base.project.option;

import android.widget.Toast;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.project.structure.extension.PSObjectCreationOption;

public abstract class AbstractCreationOption extends BaseObject implements PSObjectCreationOption {

    protected boolean checkNameIsEmpty(String name) {
        if (name.trim().isEmpty()) {
            Toast.makeText(getActivity(), "名称不能为空", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    protected boolean checkNotIdentifier(String name) {
        if (!Character.isJavaIdentifierStart(name.charAt(0))) {
            Toast.makeText(getActivity(), "名称必须为合法标识符", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }
}
