package studio.mediaview.photo;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.text.TextVirtualFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;

import studio.mediaview.photo.lib.PhotoView;
import studio.musicplayer.R;

/**
 * 图片查看视图
 * @author Scave
 */
public class PhotoWindow extends LinearLayoutCompat
        implements Window {
    public final static String CHANNEL_PHOTO = "photo";

    private VirtualFile virtualFile;
    private ViewGroup rootView;
    private TextView photoDetailText;
    private PhotoView photoView;
    private Bitmap bitmap;
    private int mode;
    private int[] modeColors = {0XFFF7F8F9, 0XFF222222, 0XFF666666};

    public PhotoWindow(@NonNull Context context) {
        super(context);
        initView(context);
    }

    private void initView(Context context) {
        LayoutInflater.from(context).inflate(R.layout.widget_window_photo, this);
        rootView = findViewById(R.id.photo_root);
        AppCompatImageView modeBtn = findViewById(R.id.photo_swap_mode);
        photoView = findViewById(R.id.photo_view);
        photoDetailText = findViewById(R.id.photo_detail);
        modeBtn.setOnClickListener(v -> {
            mode = (mode + 1) % modeColors.length;
            rootView.setBackgroundColor(modeColors[mode]);
        });
    }

    public void setModeColors(int[] colors) {
        this.modeColors = colors;
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public String getChannel() {
        return CHANNEL_PHOTO;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @SuppressLint({"SetTextI18n", "SimpleDateFormat"})
    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        if (this.bitmap != null) {
            this.bitmap.recycle();
        }
        try {
            if (virtualFile instanceof TextVirtualFile){
                InputStream inputStream = ((TextVirtualFile) virtualFile).getRealInputStream();
                this.bitmap = BitmapFactory.decodeStream(inputStream);
            }else {
                this.bitmap = BitmapFactory.decodeStream(virtualFile.openInputStream());
            }

            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            String detail = width + "x" + height;
            if (virtualFile instanceof LocalVirtualFile) {
                long time = ((LocalVirtualFile) virtualFile).getPhysicalFile().lastModified();
                String date = new SimpleDateFormat("yyyy-MM-dd hh:mm").format(time);
                detail = date + " (" + detail + ")";
            }
            photoDetailText.setText(detail);
            photoView.setImageBitmap(bitmap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        openVirtualFile(virtualFile);
    }

    @Override
    public void onClose() {
        if (this.bitmap != null) {
            this.bitmap.recycle();
        }
    }
}
