package studio.ai.base.api.partial;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public interface AIToolPartial {
    View createView(Context context, ViewGroup container);

    void showToolInvocation(String toolName, String arguments);

    void showToolResult(String toolName, String result);

    void clear();
}
