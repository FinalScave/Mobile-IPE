package studio.ai.base.api;

import com.rapid.framework.service.Service;

import studio.ai.base.api.page.AIPage;
import studio.ai.base.api.page.AIPageController;
import studio.ai.base.api.page.AIPageType;

public interface AIPageService extends Service {
    AIPage findAIPage();

    AIPageController getController();

    AIPageType getCurrentPageType();

    void switchPageType(AIPageType type);
}
