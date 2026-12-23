package studio.ai.base.api.page;

import studio.ai.base.api.partial.AIInputPartial;
import studio.ai.base.api.partial.AIMessagePartial;
import studio.ai.base.api.partial.AIToolPartial;

public interface AIPage {
    String PAGE_ID = "ai-page";

    AIPageController getController();

    default AIPageType getPageType() {
        return AIPageType.CHAT;
    }

    default AIMessagePartial getMessagePartial() {
        return null;
    }

    default AIInputPartial getInputPartial() {
        return null;
    }

    default AIToolPartial getToolPartial() {
        return null;
    }
}
