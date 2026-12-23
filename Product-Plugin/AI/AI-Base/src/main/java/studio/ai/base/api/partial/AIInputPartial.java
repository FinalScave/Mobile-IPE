package studio.ai.base.api.partial;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public interface AIInputPartial {
    View createView(Context context, ViewGroup container);

    String getInputText();

    void clearInput();

    void setOnSendListener(OnSendListener listener);

    void setEnabled(boolean enabled);

    interface OnSendListener {
        void onSend(String message);
    }
}
