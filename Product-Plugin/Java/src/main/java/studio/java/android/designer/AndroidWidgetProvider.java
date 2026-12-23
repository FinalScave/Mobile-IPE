package studio.java.android.designer;

import com.rapid.api.component.designer.element.DefaultElementClass;
import com.rapid.api.component.designer.element.DefaultElementClassGroup;
import com.rapid.api.component.designer.element.Element;
import com.rapid.api.component.designer.element.ElementClass;
import com.rapid.api.component.designer.element.ElementClassGroup;
import com.rapid.api.component.designer.element.ElementProvider;
import com.rapid.api.component.designer.property.DefaultProperty;
import com.rapid.api.component.designer.property.DefaultPropertyGroup;
import com.rapid.api.component.designer.property.Property;
import com.rapid.api.component.designer.property.PropertyGroup;

import java.util.ArrayList;
import java.util.List;

import studio.java.android.designer.element.AndroidWidgetClass;
import studio.java.android.designer.element.ViewElement;

public class AndroidWidgetProvider implements ElementProvider {
    @Override
    public List<ElementClassGroup> getElementClassGroups() {
        return makeTestData();
    }

    @Override
    public Element addElement(Element parent, ElementClass elementClass) {
        ViewElement parentEl = (ViewElement) parent;
        //AndroidWidgetClass klass = (AndroidWidgetClass) elementClass;

        return new ViewElement(elementClass, null);
    }

    private List<ElementClassGroup> makeTestData() {
        List<ElementClassGroup> result = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            List<ElementClass> items = new ArrayList<>();
            for (int j = 0; j < 5; j++) {
                List<PropertyGroup> propertyGroups = makeTestPropertyGroups();
                items.add(new DefaultElementClass(
                        "组件" + j, "描述" + j, null, propertyGroups));
            }
            ElementClassGroup group = new DefaultElementClassGroup("分类" + i, items);
            result.add(group);
        }
        return result;
    }

    private List<PropertyGroup> makeTestPropertyGroups() {
        List<PropertyGroup> result = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            List<Property> items = new ArrayList<>();
            for (int j = 0; j < 5; j++) {
                items.add(new DefaultProperty("属性" + j, "描述" + j, null));
            }
            PropertyGroup group = new DefaultPropertyGroup("分类" + i, items);
            result.add(group);
        }
        return result;
    }

}
