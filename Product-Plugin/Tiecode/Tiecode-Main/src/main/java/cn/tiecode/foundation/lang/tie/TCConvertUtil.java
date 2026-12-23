package cn.tiecode.foundation.lang.tie;

import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.hover.MarkedString;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.DiagnosticSeverity;
import com.rapid.api.lang.engine.rename.RenameDetail;
import com.rapid.api.lang.engine.signature.ParameterInfo;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.signature.SignatureInfo;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.api.lang.engine.symbol.SymbolKind;
import com.rapid.api.component.widget.editor.HighlightToken;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.UnsupportedProtocolException;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.framework.vfs.VirtualFileSystems;
import com.rapid.util.collection.CollectionUtils;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import cn.tiecode.compiler.foundation.TCDiagnostic;
import cn.tiecode.compiler.foundation.TCLogLevel;
import cn.tiecode.compiler.foundation.TCPosition;
import cn.tiecode.compiler.foundation.TCRange;
import cn.tiecode.compiler.ide.TCCompletionItem;
import cn.tiecode.compiler.ide.TCCompletionItemKind;
import cn.tiecode.compiler.ide.TCCompletionParams;
import cn.tiecode.compiler.ide.TCCompletionResult;
import cn.tiecode.compiler.ide.TCCodeAction;
import cn.tiecode.compiler.ide.TCCodeActionResult;
import cn.tiecode.compiler.ide.TCCursorParams;
import cn.tiecode.compiler.ide.TCElementInfo;
import cn.tiecode.compiler.ide.TCElementKind;
import cn.tiecode.compiler.ide.TCElementTag;
import cn.tiecode.compiler.ide.TCFormattingResult;
import cn.tiecode.compiler.ide.TCHighlightResult;
import cn.tiecode.compiler.ide.TCLocation;
import cn.tiecode.compiler.ide.TCMarkupContent;
import cn.tiecode.compiler.ide.TCProjectEdit;
import cn.tiecode.compiler.ide.TCReferenceResult;
import cn.tiecode.compiler.ide.TCRenameSymbolInfo;
import cn.tiecode.compiler.ide.TCSemanticHighlight;
import cn.tiecode.compiler.ide.TCSignatureHelpResult;
import cn.tiecode.compiler.ide.TCSourceElement;
import cn.tiecode.compiler.ide.TCSourceElementsResult;
import cn.tiecode.compiler.ide.TCTextChange;
import cn.tiecode.compiler.ide.TCTextEdit;
import cn.tiecode.compiler.ide.TCWorkspaceElementsResult;
import cn.tiecode.foundation.lang.tie.color.TieHighlightToken;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class TCConvertUtil {
    public static TCCursorParams convertAsTCCursorParams(DocumentPosition documentPosition) {
        TCCursorParams tcParams = new TCCursorParams();
        tcParams.uri = documentPosition.virtualFile.asURI();
        tcParams.position = convertAsTCPosition(documentPosition.position);
        return tcParams;
    }

    public static TCCursorParams convertAsTCCursorParams(DocumentRange documentRange) {
        TCCursorParams tcParams = new TCCursorParams();
        tcParams.uri = documentRange.virtualFile.asURI();
        tcParams.position = convertAsTCPosition(documentRange.range.start);
        return tcParams;
    }

    public static TCCompletionParams convertAsTCCompletionParams(CompletionParams params) {
        TCCompletionParams tcParams = new TCCompletionParams();
        tcParams.uri = params.virtualFile.asURI();
        tcParams.position = convertAsTCPosition(params.position);
        tcParams.lineText = params.lineText;
        tcParams.partial = params.partial;
        tcParams.triggerChar = params.triggerChar;
        return tcParams;
    }

    public static void convertIntoRapidCompletionResult(TCCompletionResult tcResult, CompletionResult result) {
        for (TCCompletionItem tcItem : tcResult.items) {
            CompletionItem item = new CompletionItem();
            item.kind = convertAsRapidCompletionItemKind(tcItem.kind);
            item.label = tcItem.label;
            item.detail = tcItem.detail;
            item.sortText = tcItem.sortKey;
            item.insertText = tcItem.insertText;
            item.additionalTextEdits = convertAsRapidTextEdits(tcItem.extraEdits);
            item.symbolName = tcItem.symbolName;
            result.add(item);
        }
    }

    public static TCPosition convertAsTCPosition(Position position) {
        TCPosition result = new TCPosition();
        result.line = position.line;
        result.column = position.character;
        return result;
    }

    public static Position convertAsRapidPosition(TCPosition tcPosition) {
        Position result = new Position();
        result.line = tcPosition.line;
        result.character = tcPosition.column;
        return result;
    }

    public static Range convertAsRapidRange(TCRange tcRange) {
        Range range = new Range();
        range.start = convertAsRapidPosition(tcRange.start);
        range.end = convertAsRapidPosition(tcRange.end);
        return range;
    }

    public static TextEdit convertAsRapidTextEdit(TCTextEdit tcEdit) {
        if (tcEdit == null || tcEdit.range == null) {
            return null;
        }
        TextEdit edit = new TextEdit();
        edit.range = convertAsRapidRange(tcEdit.range);
        edit.newText = tcEdit.newText;
        return edit;
    }

    public static List<TextEdit> convertAsRapidTextEdits(List<TCTextEdit> tcEdits) {
        if (tcEdits == null) {
            return Collections.emptyList();
        }
        List<TextEdit> result = new ArrayList<>();
        for (TCTextEdit tcEdit : tcEdits) {
            TextEdit edit = convertAsRapidTextEdit(tcEdit);
            if (edit != null) {
                result.add(edit);
            }
        }
        return result;
    }

    public static WorkspaceEdit convertAsRapidWorkspaceEdit(TCProjectEdit tcProjectEdit) {
        WorkspaceEdit workspaceEdit = new WorkspaceEdit();
        if (tcProjectEdit == null || tcProjectEdit.fileEdits == null) {
            return workspaceEdit;
        }
        try {
            for (Map.Entry<URI, List<TCTextEdit>> entry : tcProjectEdit.fileEdits.entrySet()) {
                VirtualFile virtualFile = VirtualFileSystems.getInstance().makeVirtualFile(entry.getKey());
                workspaceEdit.addChange(virtualFile, convertAsRapidTextEdits(entry.getValue()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return workspaceEdit;
    }

    public static WorkspaceEdit convertAsRapidWorkspaceEdit(VirtualFile virtualFile, List<TCTextEdit> tcEdits) {
        WorkspaceEdit workspaceEdit = new WorkspaceEdit();
        if (virtualFile != null) {
            workspaceEdit.addChange(virtualFile, convertAsRapidTextEdits(tcEdits));
        }
        return workspaceEdit;
    }

    public static Location convertAsRapidLocation(TCLocation tcLocation) {
        if (tcLocation == null || tcLocation.range == null) {
            return null;
        }
        Location location = new Location();
        try {
            if (tcLocation.uri != null) {
                location.virtualFile = VirtualFileSystems.getInstance().makeVirtualFile(tcLocation.uri);
            }
        } catch (UnsupportedProtocolException e) {
        }
        location.range = convertAsRapidRange(tcLocation.range);
        return location;
    }

    public static TCTextChange convertAsTCTextChange(com.rapid.api.lang.engine.baseModel.TextChange textChange) {
        if (textChange == null) {
            return null;
        }
        TCTextChange tcTextChange = new TCTextChange();
        if (textChange.range != null) {
            tcTextChange.range = convertAsTCRange(textChange.range);
        }
        tcTextChange.rangeLength = textChange.rangeLength == null ? 0 : textChange.rangeLength;
        tcTextChange.newText = textChange.text;
        return tcTextChange;
    }

    public static Diagnostic convertAsRapidDiagnostic(TCDiagnostic tcDiagnostic) {
        Diagnostic diagnostic = new Diagnostic();
        diagnostic.range = convertAsRapidRange(tcDiagnostic.range);
        diagnostic.severity = convertAsRapidDiagnosticSeverity(tcDiagnostic.level);
        diagnostic.code = tcDiagnostic.key;
        diagnostic.message = tcDiagnostic.message;
        return diagnostic;
    }

    public static Hover convertAsRapidHover(TCMarkupContent tcMarkupContent) {
        Hover hover = new Hover();
        MarkedString markedString = new MarkedString();
        markedString.language = "markdown";
        markedString.value = tcMarkupContent.text;
        hover.contents = Collections.singletonList(markedString);
        return hover;
    }

    public static SignatureHelp convertAsSignatureHelp(TCSignatureHelpResult tcSignatureHelpResult) {
        SignatureHelp signatureHelp= new SignatureHelp();
        ParameterInfo parameterInfo = new ParameterInfo();
        parameterInfo.label = tcSignatureHelpResult.activeParameter;
        SignatureInfo signatureInfo = new SignatureInfo();
        signatureInfo.label = tcSignatureHelpResult.signature;
        signatureInfo.parameters = Collections.singletonList(parameterInfo);
        signatureHelp.signatures = Collections.singletonList(signatureInfo);
        signatureHelp.activeSignature = 0;
        signatureHelp.activeParameter = 0;
        return signatureHelp;
    }

    public static RenameDetail convertAsRapidRenameDetail(TCRenameSymbolInfo tcRenameSymbolInfo) {
        RenameDetail renameDetail = new RenameDetail();
        renameDetail.range = convertAsRapidRange(tcRenameSymbolInfo.range);
        renameDetail.placeholder = tcRenameSymbolInfo.name;
        return renameDetail;
    }

    public static List<DocumentHighlight> convertAsRapidHighlights(TCHighlightResult tcHighlightResult) {
        if (tcHighlightResult == null || tcHighlightResult.highlights == null) {
            return Collections.emptyList();
        }
        List<DocumentHighlight> result = new ArrayList<>();
        for (TCSemanticHighlight tcHighlight : tcHighlightResult.highlights) {
            DocumentHighlight highlight = convertAsRapidHighlight(tcHighlight);
            if (highlight != null) {
                result.add(highlight);
            }
        }
        return result;
    }

    public static DocumentHighlight convertAsRapidHighlight(TCSemanticHighlight tcHighlight) {
        if (tcHighlight == null || tcHighlight.range == null) {
            return null;
        }
        DocumentHighlight highlight = new DocumentHighlight();
        highlight.range = convertAsRapidRange(tcHighlight.range);
        highlight.color = convertAsRapidHighlightToken(tcHighlight.kind);
        highlight.bold = hasElementTag(tcHighlight.tags, TCElementTag.STATIC);
        highlight.strikeThrough = hasElementTag(tcHighlight.tags, TCElementTag.DEPRECATED);
        return highlight;
    }

    public static List<TextEdit> convertAsRapidTextEdits(TCFormattingResult formattingResult) {
        if (formattingResult == null) {
            return Collections.emptyList();
        }
        return convertAsRapidTextEdits(formattingResult.edits);
    }

    public static List<Location> convertAsRapidLocations(TCReferenceResult referenceResult) {
        if (referenceResult == null || referenceResult.locations == null) {
            return Collections.emptyList();
        }
        List<Location> result = new ArrayList<>();
        for (TCLocation tcLocation : referenceResult.locations) {
            Location location = convertAsRapidLocation(tcLocation);
            if (location != null) {
                result.add(location);
            }
        }
        return result;
    }

    public static List<DocumentSymbol> convertAsRapidDocumentSymbols(TCSourceElementsResult sourceElementsResult) {
        if (sourceElementsResult == null || sourceElementsResult.elements == null) {
            return Collections.emptyList();
        }
        List<DocumentSymbol> result = new ArrayList<>();
        for (TCSourceElement sourceElement : sourceElementsResult.elements) {
            DocumentSymbol symbol = convertAsRapidDocumentSymbol(sourceElement);
            if (symbol != null) {
                result.add(symbol);
            }
        }
        return result;
    }

    public static DocumentSymbol convertAsRapidDocumentSymbol(TCSourceElement sourceElement) {
        if (sourceElement == null || sourceElement.element == null) {
            return null;
        }
        TCElementInfo elementInfo = sourceElement.element;
        DocumentSymbol symbol = new DocumentSymbol();
        symbol.name = elementInfo.name;
        symbol.detail = elementInfo.detail;
        symbol.kind = convertAsRapidSymbolKind(elementInfo.kind);
        symbol.deprecated = hasElementTag(elementInfo.tags, TCElementTag.DEPRECATED);
        if (elementInfo.range != null) {
            symbol.range = convertAsRapidRange(elementInfo.range);
        }
        if (elementInfo.identifierRange != null) {
            symbol.selectionRange = convertAsRapidRange(elementInfo.identifierRange);
        } else {
            symbol.selectionRange = symbol.range;
        }
        if (sourceElement.children != null) {
            List<DocumentSymbol> children = new ArrayList<>();
            for (TCSourceElement child : sourceElement.children) {
                DocumentSymbol childSymbol = convertAsRapidDocumentSymbol(child);
                if (childSymbol != null) {
                    children.add(childSymbol);
                }
            }
            symbol.children = children;
        }
        return symbol;
    }

    public static List<SymbolInfo> convertAsRapidSymbolInfos(TCWorkspaceElementsResult workspaceElementsResult) {
        if (workspaceElementsResult == null || workspaceElementsResult.elements == null) {
            return Collections.emptyList();
        }
        List<SymbolInfo> result = new ArrayList<>();
        for (Map.Entry<URI, List<TCElementInfo>> entry : workspaceElementsResult.elements.entrySet()) {
            List<TCElementInfo> elements = entry.getValue();
            if (elements == null) {
                continue;
            }
            for (TCElementInfo element : elements) {
                SymbolInfo symbolInfo = convertAsRapidSymbolInfo(entry.getKey(), element);
                if (symbolInfo != null) {
                    result.add(symbolInfo);
                }
            }
        }
        return result;
    }

    public static SymbolInfo convertAsRapidSymbolInfo(URI uri, TCElementInfo elementInfo) {
        if (uri == null || elementInfo == null) {
            return null;
        }
        SymbolInfo symbolInfo = new SymbolInfo();
        symbolInfo.name = elementInfo.name;
        symbolInfo.kind = convertAsRapidSymbolKind(elementInfo.kind);
        symbolInfo.deprecated = hasElementTag(elementInfo.tags, TCElementTag.DEPRECATED);
        TCLocation tcLocation = new TCLocation();
        tcLocation.uri = uri;
        tcLocation.range = elementInfo.identifierRange != null ? elementInfo.identifierRange : elementInfo.range;
        symbolInfo.location = convertAsRapidLocation(tcLocation);
        symbolInfo.containerName = elementInfo.detail;
        return symbolInfo;
    }

    public static List<CodeAction> convertAsRapidCodeActions(
            TCCodeActionResult tcCodeActionResult,
            VirtualFile virtualFile
    ) {
        if (tcCodeActionResult == null || tcCodeActionResult.actions == null) {
            return Collections.emptyList();
        }
        List<CodeAction> result = new ArrayList<>();
        for (TCCodeAction tcCodeAction : tcCodeActionResult.actions) {
            CodeAction codeAction = convertAsRapidCodeAction(tcCodeAction, virtualFile);
            if (codeAction != null) {
                result.add(codeAction);
            }
        }
        return result;
    }

    public static CodeAction convertAsRapidCodeAction(TCCodeAction tcCodeAction, VirtualFile virtualFile) {
        if (tcCodeAction == null) {
            return null;
        }
        CodeAction codeAction = new CodeAction();
        codeAction.title = tcCodeAction.title;
        codeAction.workspaceEdit = convertAsRapidWorkspaceEdit(virtualFile, tcCodeAction.edits);
        return codeAction;
    }

    private static int convertAsRapidCompletionItemKind(TCCompletionItemKind tcKind) {
        switch (tcKind) {
            case KEYWORD:
                return CompletionItemKind.Keyword;
            case SNIPPET:
                return CompletionItemKind.Snippet;
            case CLASS:
                return CompletionItemKind.Class;
            case VARIABLE:
                return CompletionItemKind.Field;
            case COMMON_METHOD:
                return CompletionItemKind.Method;
            case GETTER:
                return CompletionItemKind.Getter;
            case SETTER:
                return CompletionItemKind.Setter;
            case EVENT_DECLARE:
                return CompletionItemKind.Event;
            case ANNOTATION:
                return CompletionItemKind.Interface;
            case LITERAL:
                return CompletionItemKind.Value;
            case FILE:
                return CompletionItemKind.File;
            default:
                return CompletionItemKind.Text;
        }
    }

    private static int convertAsRapidDiagnosticSeverity(TCLogLevel logLevel) {
        switch (logLevel) {
            case DEBUG:
                return DiagnosticSeverity.TYPO;
            case INFO:
                return DiagnosticSeverity.INFO;
            case WARNING:
                return DiagnosticSeverity.WARNING;
            case ERROR:
            case FATAL:
                return DiagnosticSeverity.ERROR;
            default:
                return DiagnosticSeverity.HINT;
        }
    }

    private static TCRange convertAsTCRange(Range range) {
        TCRange result = new TCRange();
        result.start = convertAsTCPosition(range.start);
        result.end = convertAsTCPosition(range.end);
        return result;
    }

    private static int convertAsRapidHighlightToken(TCElementKind kind) {
        if (kind == null) {
            return EditorColorScheme.TEXT_NORMAL;
        }
        switch (kind) {
            case CLASS:
                return HighlightToken.CLASS;
            case VARIABLE:
            case PARAMETER:
                return HighlightToken.VARIABLE;
            case COMMON_METHOD:
            case GETTER:
            case SETTER:
            case EVENT_DECLARE:
            case EVENT:
                return HighlightToken.FUNCTION;
            case ANNOTATION:
                return TieHighlightToken.ANNOTATION;
            default:
                return EditorColorScheme.TEXT_NORMAL;
        }
    }

    private static int convertAsRapidSymbolKind(TCElementKind kind) {
        if (kind == null) {
            return SymbolKind.UNKNWON;
        }
        switch (kind) {
            case CLASS:
                return SymbolKind.CLASS;
            case VARIABLE:
                return SymbolKind.VARIABLE;
            case COMMON_METHOD:
                return SymbolKind.METHOD;
            case GETTER:
            case SETTER:
                return SymbolKind.PROPERTY;
            case EVENT_DECLARE:
            case EVENT:
                return SymbolKind.EVENT;
            case PARAMETER:
                return SymbolKind.TYPE_PARAMETER;
            case ANNOTATION:
                return SymbolKind.ANNOTATION;
            default:
                return SymbolKind.UNKNWON;
        }
    }

    private static boolean hasElementTag(List<TCElementTag> tags, TCElementTag target) {
        return tags != null && tags.contains(target);
    }
}
