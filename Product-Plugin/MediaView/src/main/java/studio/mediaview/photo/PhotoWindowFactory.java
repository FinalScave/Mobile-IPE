package studio.mediaview.photo;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.WindowFactory;
import com.rapid.framework.vfs.VirtualFile;

public class PhotoWindowFactory implements WindowFactory {
    @Override
    public Window create(VirtualFile virtualFile) {
        return new PhotoWindow(Platform.getActivity());
    }
}
