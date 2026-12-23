package studio.git;

import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.framework.data.DataHolder;

public class GitMenuAction extends BaseDomainMenuAction {
    private final static String ID_GIT = "ID_GIT";

    @Override
    public void perform(DataHolder arg) {
        getService(ServiceKeys.PAGE).openToolPage(GitToolPage.ID_GIT);
    }

    @Override
    public String getId() {
        return ID_GIT;
    }

    @Override
    public String getTitle() {
        return getApplicationContext().getString(R.string.title_domain_right_git);
    }

    @Override
    public Drawable getIcon() {
        return ContextCompat.getDrawable(getActivity(), R.drawable.ic_domain_menu_git);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return true;
    }
}
