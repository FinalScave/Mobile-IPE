package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionResult;

public interface Completion {
    void complete(CompletionContext context, CompletionResult result, CancellationToken token);

    class Priority {
        public static int iota = 0;
        public static final int SNIPPET = iota;
        public static final int LOCAL = iota++;
        public static final int FIELD = iota++;
        public static final int INHERITED_FIELD = iota++;
        public static final int METHOD = iota++;
        public static final int INHERITED_METHOD = iota++;
        public static final int OBJECT_METHOD = iota++;
        public static final int INNER_CLASS = iota++;
        public static final int INHERITED_INNER_CLASS = iota++;
        public static final int IMPORTED_CLASS = iota++;
        public static final int NOT_IMPORTED_CLASS = iota++;
        public static final int KEYWORD = iota++;
        public static final int PACKAGE_MEMBER = iota++;
        public static final int CASE_LABEL = iota++;
    }
}
