
package studio.apksupport.install;

import android.app.Activity;

import com.rapid.api.ext.framework.BaseObject;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.structure.PSObject;
import com.rapid.util.android.ContentUtils;

public class ApkInstallOpeningOption extends BaseObject implements PSObjectOpeningOption {
    @Override
    public String getId() {
        return "installApk";
    }

    @Override
    public String getName() {
        return "安装APK";
    }

    @Override
    public void open(PSObject object) {
        if (object instanceof PSFile) {
            Activity activity = getActivity();
            ContentUtils.installApk(activity, ((PSFile) object).getFile().getPath());
        }
    }
}