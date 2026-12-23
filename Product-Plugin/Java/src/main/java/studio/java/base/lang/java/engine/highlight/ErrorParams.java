package studio.java.base.lang.java.engine.highlight;

import com.rapid.api.lang.engine.lint.Diagnostic;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class ErrorParams {
    public URI uri;
    public List<Diagnostic> diagnostics = new ArrayList<>();
}
