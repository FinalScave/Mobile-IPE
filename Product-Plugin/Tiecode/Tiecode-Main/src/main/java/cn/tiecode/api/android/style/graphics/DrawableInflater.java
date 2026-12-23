package cn.tiecode.api.android.style.graphics;

import android.content.Context;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.core.graphics.PathParser;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Drawable Xml解析器
 *
 * @author Scave
 */
public class DrawableInflater {
    private final Context context;

    public DrawableInflater(Context context) {
        this.context = context;
    }

    public Drawable inflate(String data, RectF rect) {
        Drawable drawable = null;
        try {
            XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
            parser.setInput(new StringReader(data));
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("vector".equals(name)) {
                        int attributeCount = parser.getAttributeCount();
                        SizeData sizeData = new SizeData();
                        for (int i = 0; i < attributeCount; i++) {
                            String attributeName = parser.getAttributeName(i);
                            String attributeValue = parser.getAttributeValue(i);
                            switch (attributeName) {
                                case "android:width":
                                    sizeData.width = attributeValue;
                                    break;
                                case "android:height":
                                    sizeData.height = attributeValue;
                                    break;
                            }
                        }
                        drawable = processVector(parser, rect);
                    } else if ("selector".equals(name)) {
                        drawable = processSelector(parser, rect);
                    } else if ("shape".equals(name)) {
                        drawable = processSingleShape(parser, rect);
                    }
                }
                type = parser.next();
            }
        } catch (XmlPullParserException | IOException e) {
            e.printStackTrace();
        }
        return drawable;
    }

    private Drawable processVector(XmlPullParser parser, RectF rect) {
        List<PathData> list = new ArrayList<>();
        try {
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("path".equals(name)) {
                        PathData data = processPath(parser);
                        list.add(data);
                    }
                }
                type = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        if (list.size() == 0) {
            return null;
        }
        Drawable drawable = new TieVectorDrawable(context, list, rect);
        return drawable;
    }

    private PathData processPath(XmlPullParser parser) {
        PathData data = new PathData();
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String attributeName = parser.getAttributeName(i);
            String attributeValue = parser.getAttributeValue(i);
            switch (attributeName) {
                case "android:pathData":
                    data.path = PathParser.createPathFromPathData(attributeValue);
                    break;
                case "android:fillColor":
                    data.fillColor = attributeValue;
                    break;
                case "android:strokeWidth":
                    data.strokeWidth = attributeValue;
                    break;
                case "android:strokeColor":
                    data.strokeColor = attributeValue;
                    break;
            }
        }
        return data;
    }

    private Drawable processSelector(XmlPullParser parser, RectF rect) {
        List<Item> list = new ArrayList<>();
        try {
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("item".equals(name)) {
                        Item item = processItem(parser);
                        list.add(item);
                    }
                }
                type = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        if (list.size() == 0) {
            return null;
        }
        Drawable drawable = new TieShapeDrawable(context, list.get(0).shape, rect);
        return drawable;
    }

    private Drawable processSingleShape(XmlPullParser parser, RectF rect) {
        Shape shape = new Shape();
        try {
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    switch (name) {
                        case "corners":
                            shape.corners = processCorners(parser);
                            break;
                        case "solid":
                            shape.solid = processSolid(parser);
                            break;
                        case "stroke":
                            shape.stroke = processStroke(parser);
                            break;
                    }
                }
                type = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        if (shape == null) {
            return null;
        }
        Drawable drawable = new TieShapeDrawable(context, shape, rect);
        return drawable;
    }

    private Item processItem(XmlPullParser parser) {
        Item item = new Item();
        try {
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("shape".equals(name)) {
                        Shape shape = processShape(parser);
                        item.shape = shape;
                    }
                }
                type = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        return item;
    }

    private Shape processShape(XmlPullParser parser) {
        Shape shape = new Shape();
        try {
            int type = parser.next();
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    switch (name) {
                        case "corners":
                            shape.corners = processCorners(parser);
                            break;
                        case "solid":
                            shape.solid = processSolid(parser);
                            break;
                        case "stroke":
                            shape.stroke = processStroke(parser);
                            break;
                    }
                }
                type = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            e.printStackTrace();
        }
        return shape;
    }

    private Corners processCorners(XmlPullParser parser) {
        Corners corners = new Corners();
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String attributeName = parser.getAttributeName(i);
            String attributeValue = parser.getAttributeValue(i);
            switch (attributeName) {
                case "android:radius":
                    corners.radius = attributeValue;
                    break;
                case "android:topLeftRadius":
                    corners.topLeftRadius = attributeValue;
                    break;
                case "android:topRightRadius":
                    corners.topRightRadius = attributeValue;
                    break;
                case "android:bottomLeftRadius":
                    corners.bottomLeftRadius = attributeValue;
                    break;
                case "android:bottomRightRadius":
                    corners.bottomRightRadius = attributeValue;
                    break;
            }
        }
        return corners;
    }

    private Solid processSolid(XmlPullParser parser) {
        Solid solid = new Solid();
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String attributeName = parser.getAttributeName(i);
            String attributeValue = parser.getAttributeValue(i);
            if ("android:color".equals(attributeName)) {
                solid.color = attributeValue;
            }
        }
        return solid;
    }

    private Stroke processStroke(XmlPullParser parser) {
        Stroke stroke = new Stroke();
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            String attributeName = parser.getAttributeName(i);
            String attributeValue = parser.getAttributeValue(i);
            switch (attributeName) {
                case "android:color":
                    stroke.color = attributeValue;
                    break;
                case "android:width":
                    stroke.width = attributeValue;
                    break;
                case "android:dashWidth":
                    stroke.dashWidth = attributeValue;
                    break;
            }
        }
        return stroke;
    }
}