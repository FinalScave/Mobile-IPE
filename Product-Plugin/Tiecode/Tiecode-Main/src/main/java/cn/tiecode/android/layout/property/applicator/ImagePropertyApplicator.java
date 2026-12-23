package cn.tiecode.android.layout.property.applicator;

import android.content.Context;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import com.rapid.api.Platform;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Locale;

import cn.tiecode.android.layout.util.LayoutResourcePathResolver;
import cn.tiecode.api.android.layout.applicator.PropertyApplicator;
import cn.tiecode.api.android.style.graphics.DrawableInflater;
import cn.tiecode.compiler.ide.tly.TLYOperator;
import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 默认属性设置器
 *
 * @author Scave
 */
public class ImagePropertyApplicator implements PropertyApplicator {
    private final DrawableInflater inflater;
    private final String currentPath;

    public ImagePropertyApplicator(Context context, String currentPath) {
        this.inflater = new DrawableInflater(context);
        this.currentPath = currentPath;
    }

    @Override
    public void apply(Object component, TLYProperty property) {
        Class<?> componentClass = component.getClass();
        try {
            Method method = componentClass.getMethod("getView");
            View view = (View) method.invoke(component);
            Object propertyValue = TLYOperator.getPropertyValue(property);
            if (!(propertyValue instanceof String)) {
                return;
            }
            String value = (String) propertyValue;
            File file = LayoutResourcePathResolver.searchRes(currentPath, value, Platform.getProject().getProjectDir());
            if (file == null) {
                return;
            }
            String path = file.getPath();
            Drawable drawable;
            if (path.toLowerCase(Locale.ROOT).endsWith(".xml")) {
                int w = View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
                int h = View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
                view.measure(w, h);
                RectF rectF = new RectF(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
                drawable = inflater.inflate(FileUtils.readFile(file), rectF);
            } else {
                drawable = BitmapDrawable.createFromPath(path);
            }
            if (view instanceof ImageView) {
                ((ImageView) view).setImageDrawable(drawable);
            } else {
                view.setBackground(drawable);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void applyParent(Object parent, Object component, Class<?> componentClass, TLYProperty property) {

    }
}
