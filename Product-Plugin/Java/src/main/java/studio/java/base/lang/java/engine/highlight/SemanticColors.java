package studio.java.base.lang.java.engine.highlight;

import com.rapid.framework.data.document.Range;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class SemanticColors {
    public URI uri;
    public List<Range> statics = new ArrayList<>(), fields = new ArrayList<>();
}
