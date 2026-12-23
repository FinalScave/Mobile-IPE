package studio.java.android.designer.element;

import android.graphics.drawable.Drawable;

import com.rapid.api.component.designer.element.DefaultElementClass;
import com.rapid.api.component.designer.property.PropertyGroup;

import java.util.List;

public class AndroidWidgetClass extends DefaultElementClass {

    public AndroidWidgetClass(String name, String description, Drawable icon, List<PropertyGroup> propertyGroups) {
        super(name, description, icon, propertyGroups);
    }
}
