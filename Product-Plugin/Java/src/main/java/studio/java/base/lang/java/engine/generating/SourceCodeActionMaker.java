package studio.java.base.lang.java.engine.generating;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.action.CodeActionMaker;

import java.util.List;

public class SourceCodeActionMaker extends CodeActionMaker {

    public SourceCodeActionMaker(CompilerService compiler) {
        super(compiler);
    }

    public List<CodeAction> codeActions(DocumentRange documentRange) {
        return null;
    }
}