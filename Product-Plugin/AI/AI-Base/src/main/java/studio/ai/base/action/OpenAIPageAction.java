package studio.ai.base.action;

import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.menu.BaseDomainMenuAction;
import com.rapid.api.project.CodeProject;
import com.rapid.framework.data.DataHolder;

import studio.ai.base.R;
import studio.ai.base.api.page.AIPage;

public class OpenAIPageAction extends BaseDomainMenuAction {
    public static final String ID = "id_ai_open_ai_page";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getTitle() {
        return "打开AI助手";
    }

    @Override
    public Drawable getIcon() {
        return ContextCompat.getDrawable(getActivity(), R.drawable.ic_ai_assistant);
    }

    @Override
    public void perform(DataHolder arg) {
        getService(DomainServiceKeys.PAGE).openToolPage(AIPage.PAGE_ID);
    }

    @Override
    public boolean isEnabled(DataHolder arg) {
        return getProject() instanceof CodeProject;
    }
}
