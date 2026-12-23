package studio.ai.base.api.partial;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

import studio.ai.base.api.page.ChatMessage;

public interface AIMessagePartial {
    View createView(Context context, ViewGroup container);

    List<ChatMessage> getMessages();

    void addMessage(ChatMessage message);

    void notifyDataChanged();

    void notifyItemChanged(int index);

    void notifyItemInserted(int index);

    void notifyItemChanged(int index, Object payload);

    void removeMessage(int index);

    void notifyItemRemoved(int index);

    void scrollToBottom();

    boolean shouldAutoScroll();

    void post(Runnable action);
}
