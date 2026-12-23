package com.qiplat.develop.framework.project.lang;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.ArrayMap;

import com.qiplat.develop.BuildConfig;
import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.domain.DomainEventKeys;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.LanguageContext;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.action.CodeActionContext;
import com.rapid.api.lang.engine.action.CodeActionProvider;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.definition.DefinitionProvider;
import com.rapid.api.lang.engine.formatting.FormattingProvider;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.highlight.HighlightProvider;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.hover.HoverProvider;
import com.rapid.api.lang.engine.implementation.ImplementationProvider;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.LintProvider;
import com.rapid.api.lang.engine.refactor.RefactorProvider;
import com.rapid.api.lang.engine.reference.ReferenceProvider;
import com.rapid.api.lang.engine.rename.RenameDetail;
import com.rapid.api.lang.engine.rename.RenameProvider;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.signature.SignatureProvider;
import com.rapid.api.lang.engine.source.SourceGeneratingProvider;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.api.lang.engine.symbol.SymbolProvider;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.api.project.Project;
import com.rapid.api.project.event.ProjectFileEvent;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.annotation.Desc;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.Pair;
import com.rapid.util.collection.CollectionUtils;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.CodeEditor;

public class LanguageEngineDriver {
    private static final long SEMANTIC_HIGHLIGHT_DELAY_MS = 120L;
    private static final long LINT_DELAY_MS = 450L;
    private static final int DOCUMENT_SYNC_RETRY_LIMIT = 20;

    private static final int VALIDATE_VERSION = 1;
    private static final int VALIDATE_CURSOR = 1 << 1;

    private enum TaskPriority {
        FRONT,
        NORMAL
    }

    private static class Holder {
        final static LanguageEngineDriver INSTANCE = new LanguageEngineDriver();
    }

    public static LanguageEngineDriver getInstance() {
        return Holder.INSTANCE;
    }

    private final Object taskLock = new Object();
    private final Map<String, TaskState> latestTasks = new HashMap<>();
    private final Map<String, Long> latestGenerations = new HashMap<>();
    private final Map<String, Integer> documentSyncVersions = new HashMap<>();
    private final AtomicLong generationCounter = new AtomicLong();
    private final LanguageEngineTransaction transaction = new LanguageEngineTransaction();

    private HandlerThread workerThread;
    private Handler workerHandler;
    private Handler mainHandler;
    private Project project;
    private LanguageManager languageManager;
    private volatile long sessionId;
    private TaskState runningTask;

    private LanguageEngineDriver() {
    }

    public void openProject(Handler mainHandler, Project project, LanguageManager languageManager) {
        sessionId++;
        closeWorkerThread();
        this.mainHandler = mainHandler;
        this.project = project;
        this.languageManager = languageManager;
        synchronized (taskLock) {
            latestTasks.clear();
            latestGenerations.clear();
            documentSyncVersions.clear();
            runningTask = null;
        }

        workerThread = new HandlerThread("LanguageEngineDriver");
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());

        ContextFramework framework = Platform.getFramework();
        framework.addEvent(ProjectEventKeys.FILE, projectFileEvent);
        framework.addEvent(DomainEventKeys.WINDOW, windowEvent);

        transaction.open();
        notifyContextOpenProject(project, languageManager);
    }

    public void closeProject() {
        Project closingProject = project;
        LanguageManager closingLanguageManager = languageManager;
        HandlerThread closingThread = workerThread;
        Handler closingHandler = workerHandler;

        sessionId++;
        cancelAllTasks();

        if (closingHandler != null && closingLanguageManager != null) {
            closingHandler.post(() -> notifyContextCloseProject(closingProject, closingLanguageManager));
        }

        ContextFramework framework = Platform.getFramework();
        framework.removeEvent(ProjectEventKeys.FILE, projectFileEvent);
        framework.removeEvent(DomainEventKeys.WINDOW, windowEvent);

        this.mainHandler = null;
        this.project = null;
        this.languageManager = null;
        this.workerHandler = null;
        this.workerThread = null;

        synchronized (taskLock) {
            latestTasks.clear();
            latestGenerations.clear();
            documentSyncVersions.clear();
            runningTask = null;
        }

        if (closingThread != null) {
            closingThread.quitSafely();
        }
        transaction.close();
    }

    public void requestCompletion(Editor editor,
                                  RequestCallback<Pair<CompletionParams, CompletionResult>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            notifyEmptyCompletion(callback);
            return;
        }
        CompletionProvider completionProvider = engine.getCompletion();
        if (completionProvider == null) {
            notifyEmptyCompletion(callback);
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        CompletionParams completionParams = createCompletionParams(editor);
        if (completionParams == null) {
            notifyEmptyCompletion(callback);
            return;
        }
        CompletionResult result = new CompletionResult();
        cancelInteractiveTasks(editor);
        submitTask(TaskSpec.latest(
                keyForEditor("completion", editor),
                TaskPriority.FRONT,
                snapshot,
                0L,
                state -> {
                    try {
                        completionProvider.complete(completionParams, result, state.token);
                    } catch (Throwable ignore) {
                    }
                    if (state.token.isCancellationRequested) {
                        return;
                    }
                    sortCompletionResult(snapshot.languageId, result);
                    postToMain(state, VALIDATE_VERSION | VALIDATE_CURSOR,
                            () -> callback.onResult(new Pair<>(completionParams, result)));
                    postToMain(state, VALIDATE_VERSION, () -> scheduleDocumentAnalysis(editor));
                }
        ));
    }

    public void cancelCompletion(Editor editor) {
        cancelKeys(keyForEditor("completion", editor));
    }

    private void notifyEmptyCompletion(RequestCallback<Pair<CompletionParams, CompletionResult>> callback) {
        callback.onResult(new Pair<>(null, new CompletionResult()));
    }

    public void requestLint(Editor editor) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        LintProvider lintProvider = engine.getLint();
        if (lintProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditorFile("lint", editor),
                TaskPriority.NORMAL,
                snapshot,
                LINT_DELAY_MS,
                state -> {
                    List<Diagnostic> diagnostics;
                    try {
                        diagnostics = lintProvider.lint(snapshot.virtualFile, state.token);
                    } catch (Throwable ignore) {
                        diagnostics = Collections.emptyList();
                    }
                    if (diagnostics == null) {
                        diagnostics = Collections.emptyList();
                    }
                    List<Diagnostic> finalDiagnostics = diagnostics;
                    postToMain(state, VALIDATE_VERSION, () -> editor.showDiagnostics(finalDiagnostics));
                }
        ));
    }

    public boolean shouldShowSignatureHelp(Editor editor, String insertedText) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return false;
        }
        SignatureProvider signatureProvider = engine.getSignatureHelp();
        if (signatureProvider == null) {
            return false;
        }
        return signatureProvider.shouldTrigger(insertedText);
    }

    public void requestSignatureHelp(Editor editor) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        SignatureProvider signatureProvider = engine.getSignatureHelp();
        if (signatureProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("signature", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    SignatureHelp signatureHelp;
                    try {
                        signatureHelp = signatureProvider.signatureHelp(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        signatureHelp = null;
                    }
                    SignatureHelp finalSignatureHelp = signatureHelp;
                    postToMain(state, VALIDATE_VERSION | VALIDATE_CURSOR,
                            () -> editor.showSignatureHelp(finalSignatureHelp));
                }
        ));
    }

    public void requestSemanticHighlight(Editor editor) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        HighlightProvider highlightProvider = engine.getHighlight();
        if (highlightProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditorFile("semanticHighlight", editor),
                TaskPriority.NORMAL,
                snapshot,
                SEMANTIC_HIGHLIGHT_DELAY_MS,
                state -> {
                    List<DocumentHighlight> highlights;
                    try {
                        highlights = highlightProvider.documentHighlights(snapshot.virtualFile, state.token);
                    } catch (Throwable ignore) {
                        highlights = Collections.emptyList();
                    }
                    if (highlights == null) {
                        highlights = Collections.emptyList();
                    }
                    List<DocumentHighlight> finalHighlights = highlights;
                    postToMain(state, VALIDATE_VERSION, () -> editor.highlights(finalHighlights));
                }
        ));
    }

    public void requestHover(Editor editor) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        HoverProvider hoverProvider = engine.getHover();
        if (hoverProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("hover", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    Hover hover;
                    try {
                        hover = hoverProvider.hover(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        hover = null;
                    }
                    if (hover == null) {
                        return;
                    }
                    Hover finalHover = hover;
                    postToMain(state, VALIDATE_VERSION | VALIDATE_CURSOR, () -> editor.showHover(finalHover));
                }
        ));
    }

    public void requestDefinitions(Editor editor, RequestCallback<List<Location>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        DefinitionProvider definitionProvider = engine.getDefinition();
        if (definitionProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("definition", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<Location> locations;
                    try {
                        locations = definitionProvider.gotoDefinitions(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        locations = Collections.emptyList();
                    }
                    List<Location> finalLocations = locations;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalLocations));
                }
        ));
    }

    public void requestImplementations(Editor editor, RequestCallback<List<Location>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        ImplementationProvider implementationProvider = engine.getImplementation();
        if (implementationProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("implementation", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<Location> locations;
                    try {
                        locations = implementationProvider.gotoImplementation(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        locations = Collections.emptyList();
                    }
                    List<Location> finalLocations = locations;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalLocations));
                }
        ));
    }

    public void requestReferences(Editor editor, RequestCallback<List<Location>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        ReferenceProvider referenceProvider = engine.getReference();
        if (referenceProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("reference", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<Location> locations;
                    try {
                        locations = referenceProvider.findReferences(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        locations = Collections.emptyList();
                    }
                    List<Location> finalLocations = locations;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalLocations));
                }
        ));
    }

    public boolean shouldFormatting(Editor editor, String insertedText) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return false;
        }
        FormattingProvider formattingProvider = engine.getFormatting();
        if (formattingProvider == null) {
            return false;
        }
        return formattingProvider.shouldFormat(insertedText);
    }

    public void requestFormatting(Editor editor) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        FormattingProvider formattingProvider = engine.getFormatting();
        if (formattingProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("formatting", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<TextEdit> textEdits;
                    try {
                        textEdits = formattingProvider.formatting(snapshot.documentRange(), state.token);
                    } catch (Throwable ignore) {
                        textEdits = Collections.emptyList();
                    }
                    List<TextEdit> finalTextEdits = textEdits;
                    postToMain(state, VALIDATE_VERSION, () -> editor.doTextEdits(finalTextEdits));
                }
        ));
    }

    public void prepareRename(Editor editor, RequestCallback2<RenameProvider, RenameDetail> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        RenameProvider renameProvider = engine.getRename();
        if (renameProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("prepareRename", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    RenameDetail renameDetail;
                    try {
                        renameDetail = renameProvider.prepareRename(snapshot.documentPosition(), state.token);
                    } catch (Throwable ignore) {
                        renameDetail = null;
                    }
                    RenameDetail finalRenameDetail = renameDetail;
                    postToMain(state, VALIDATE_VERSION | VALIDATE_CURSOR,
                            () -> callback.onResult(renameProvider, finalRenameDetail));
                }
        ));
    }

    public void requestRename(Editor editor, RenameDetail detail,
                              String newName, RequestCallback<WorkspaceEdit> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        RenameProvider renameProvider = engine.getRename();
        if (renameProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        DocumentRange documentRange = new DocumentRange(snapshot.virtualFile, copyRange(detail.range));
        submitTask(TaskSpec.latest(
                keyForEditor("rename", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    WorkspaceEdit workspaceEdit;
                    try {
                        workspaceEdit = renameProvider.rename(documentRange, newName, state.token);
                    } catch (Throwable ignore) {
                        workspaceEdit = null;
                    }
                    WorkspaceEdit finalWorkspaceEdit = workspaceEdit;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalWorkspaceEdit));
                }
        ));
    }

    public void requestRefactor(Editor editor, RequestCallback<List<CodeAction>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        RefactorProvider refactorProvider = engine.getRefactor();
        if (refactorProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("refactor", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<CodeAction> codeActions;
                    try {
                        codeActions = refactorProvider.codeActions(snapshot.documentRange(), state.token);
                    } catch (Throwable ignore) {
                        codeActions = Collections.emptyList();
                    }
                    List<CodeAction> finalCodeActions = codeActions;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalCodeActions));
                }
        ));
    }

    public void requestSourceGenerating(Editor editor, RequestCallback<List<CodeAction>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        SourceGeneratingProvider sourceGeneratingProvider = engine.getSourceGenerating();
        if (sourceGeneratingProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        submitTask(TaskSpec.latest(
                keyForEditor("sourceGenerating", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<CodeAction> codeActions;
                    try {
                        codeActions = sourceGeneratingProvider.codeActions(snapshot.documentRange(), state.token);
                    } catch (Throwable ignore) {
                        codeActions = Collections.emptyList();
                    }
                    List<CodeAction> finalCodeActions = codeActions;
                    postToMain(state, VALIDATE_VERSION, () -> callback.onResult(finalCodeActions));
                }
        ));
    }

    public void requestInspiration(Editor editor, RequestCallback<List<CodeAction>> callback) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        CodeActionProvider codeActionProvider = engine.getCodeAction();
        if (codeActionProvider == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        List<Diagnostic> diagnostics = editor.queryCursorDiagnostics();
        CodeActionContext actionContext = new CodeActionContext(diagnostics);
        submitTask(TaskSpec.latest(
                keyForEditor("inspiration", editor),
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    List<CodeAction> codeActions;
                    try {
                        codeActions = codeActionProvider.codeActions(
                                snapshot.documentRange(), actionContext, state.token);
                    } catch (Throwable ignore) {
                        codeActions = Collections.emptyList();
                    }
                    List<CodeAction> finalCodeActions = codeActions;
                    postToMain(state, VALIDATE_VERSION | VALIDATE_CURSOR,
                            () -> callback.onResult(finalCodeActions));
                }
        ));
    }

    public void findSymbols(
            String query,
            RequestCallback<Map<@Desc("LanguageId") String, List<SymbolInfo>>> callback
    ) {
        LanguageManager usedLanguageManager = languageManager;
        if (usedLanguageManager == null) {
            callback.onResult(Collections.emptyMap());
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, null);
        submitTask(TaskSpec.latest(
                "workspace:symbols",
                TaskPriority.NORMAL,
                snapshot,
                0L,
                state -> {
                    Map<@Desc("FileType") String, List<SymbolInfo>> map = new ArrayMap<>();
                    usedLanguageManager.forEachLanguageWithEngine(pair -> {
                        if (state.token.isCancellationRequested) {
                            return;
                        }
                        LanguageEngine engine = pair.getValue();
                        SymbolProvider symbolProvider = engine.getSymbol();
                        if (symbolProvider != null) {
                            List<SymbolInfo> symbols;
                            try {
                                symbols = symbolProvider.workspaceSymbols(query, state.token);
                            } catch (Throwable ignore) {
                                symbols = Collections.emptyList();
                            }
                            if (!CollectionUtils.isEmpty(symbols)) {
                                String languageId = pair.getKey();
                                LanguageFactory factory = usedLanguageManager.getLanguageFactory(languageId);
                                map.put(factory != null ? factory.getAssociateFileType() : languageId, symbols);
                            }
                        }
                    });
                    postToMain(state, 0, () -> callback.onResult(map));
                }
        ));
    }

    public void notifyDocumentChanged(Editor editor) {
        notifyDocumentChanged(editor, false);
    }

    public void notifyDocumentChanged(Editor editor, boolean analyzeAfterChange) {
        LanguageEngine engine = getEngine(editor);
        if (engine == null) {
            return;
        }
        LanguageContext context = engine.getContext();
        if (context == null) {
            return;
        }
        RequestSnapshot snapshot = RequestSnapshot.capture(sessionId, editor);
        String newText = editor.getText().toString();
        markDocumentSyncPending(snapshot);
        cancelDocumentAnalysisTasks(editor);
        submitTask(TaskSpec.latest(
                keyForVirtualFile("contextChange", snapshot.virtualFile),
                TaskPriority.FRONT,
                snapshot,
                0L,
                false,
                state -> {
                    try {
                        context.didChangeDocumentContent(snapshot.virtualFile, newText);
                    } catch (Throwable ignore) {
                    }
                    if (!state.token.isCancellationRequested && isTaskCurrent(state)) {
                        markDocumentSynced(snapshot);
                    }
                    if (analyzeAfterChange && !state.token.isCancellationRequested) {
                        postToMain(state, VALIDATE_VERSION, () -> scheduleDocumentAnalysis(editor));
                    }
                }
        ));
    }

    public void addStatistic(String language, String symbol) {
        transaction.addStatistic(language, symbol);
    }

    public void syncLocalStatistics() {
        transaction.syncLocalStatistics();
    }

    private CompletionParams createCompletionParams(Editor editor) {
        if (!(editor instanceof CodeEditor)) {
            return null;
        }
        CodeEditor codeEditor = (CodeEditor) editor;
        CompletionParams completionParams = new CompletionParams();
        completionParams.virtualFile = editor.getVirtualFile();
        completionParams.position = editor.getCursorPosition();
        completionParams.content = editor.getText().toString();
        CharPosition left = codeEditor.getCursor().left();
        Content text = codeEditor.getText();
        String lineText = text.getLine(left.line).toString();
        completionParams.lineText = lineText;
        completionParams.partial = getPartial(lineText, left.column);
        try {
            completionParams.triggerChar = text.charAt(left.index - 1);
            if (!codeEditor.getEditorLanguage().isCompletionChar(completionParams.triggerChar)) {
                return null;
            }
        } catch (Exception ignore) {
        }
        return completionParams;
    }

    private void sortCompletionResult(String languageId, CompletionResult result) {
        result.sort((o1, o2) -> {
            int count1 = getCompletionUseCount(languageId, o1.symbolName);
            int count2 = getCompletionUseCount(languageId, o2.symbolName);
            return -Integer.compare(count1, count2);
        });
    }

    private int getCompletionUseCount(String languageId, String symbolName) {
        if (symbolName == null) {
            return 0;
        }
        CompletionStatistic statistic = transaction.getStatistic(languageId, symbolName);
        return statistic == null ? 0 : statistic.getCount();
    }

    private void scheduleDocumentAnalysis(Editor editor) {
        requestSemanticHighlight(editor);
        requestLint(editor);
    }

    private void cancelInteractiveTasks(Editor editor) {
        cancelCursorInfoTasks(editor);
        cancelDocumentAnalysisTasks(editor);
    }

    private void cancelCursorInfoTasks(Editor editor) {
        cancelKeys(
                keyForEditor("hover", editor),
                keyForEditor("signature", editor),
                keyForEditor("inspiration", editor),
                keyForEditor("prepareRename", editor)
        );
    }

    private void cancelDocumentAnalysisTasks(Editor editor) {
        cancelKeys(
                keyForEditorFile("semanticHighlight", editor),
                keyForEditorFile("lint", editor)
        );
    }

    private void notifyContextOpenProject(Project usedProject, LanguageManager usedLanguageManager) {
        if (usedProject == null || usedLanguageManager == null) {
            return;
        }
        submitContextTask(() -> usedLanguageManager.forEachEngine(languageEngine -> {
            LanguageContext context = languageEngine.getContext();
            if (context != null) {
                try {
                    context.dipOpenProject(usedProject);
                } catch (Throwable ignore) {
                }
            }
        }));
    }

    private void notifyContextCloseProject(Project usedProject, LanguageManager usedLanguageManager) {
        if (usedProject == null || usedLanguageManager == null) {
            return;
        }
        usedLanguageManager.forEachEngine(languageEngine -> {
            LanguageContext context = languageEngine.getContext();
            if (context != null) {
                try {
                    context.didCloseProject(usedProject);
                } catch (Throwable ignore) {
                }
            }
        });
    }

    private void submitForEachContext(ContextAction action) {
        LanguageManager usedLanguageManager = languageManager;
        if (usedLanguageManager == null) {
            return;
        }
        submitContextTask(() -> usedLanguageManager.forEachEngine(languageEngine -> {
            LanguageContext context = languageEngine.getContext();
            if (context != null) {
                try {
                    action.accept(context);
                } catch (Throwable ignore) {
                }
            }
        }));
    }

    private void submitContextTask(Runnable runnable) {
        submitTask(TaskSpec.unique(
                "context",
                RequestSnapshot.capture(sessionId, null),
                state -> runnable.run()
        ));
    }

    private void submitTask(TaskSpec spec) {
        Handler handler = workerHandler;
        if (handler == null || spec == null || spec.runner == null) {
            return;
        }
        TaskState state = new TaskState(
                spec.key,
                spec.snapshot,
                spec.latestOnly,
                spec.cancellable,
                spec.requiresSyncedDocument,
                generationCounter.incrementAndGet()
        );
        TaskState oldState = null;
        synchronized (taskLock) {
            if (spec.latestOnly) {
                oldState = latestTasks.put(spec.key, state);
                latestGenerations.put(spec.key, state.generation);
            }
        }
        cancelState(oldState, handler);
        Runnable runnable = () -> runTask(state, spec.runner);
        Message message = Message.obtain(handler, runnable);
        message.obj = state;
        if (spec.priority == TaskPriority.FRONT) {
            handler.sendMessageAtFrontOfQueue(message);
        } else if (spec.delayMillis > 0L) {
            handler.sendMessageDelayed(message, spec.delayMillis);
        } else {
            handler.sendMessage(message);
        }
    }

    private void runTask(TaskState state, TaskRunner runner) {
        if (!isTaskCurrent(state)) {
            return;
        }
        if (yieldUntilDocumentSynced(state, runner)) {
            return;
        }
        synchronized (taskLock) {
            runningTask = state;
        }
        try {
            runner.run(state);
        } catch (Throwable e) {
            if (BuildConfig.DEBUG) {
                e.printStackTrace();
            }
        } finally {
            synchronized (taskLock) {
                if (runningTask == state) {
                    runningTask = null;
                }
                if (latestTasks.get(state.key) == state) {
                    latestTasks.remove(state.key);
                }
            }
        }
    }

    private void postToMain(TaskState state, int validationFlags, Runnable runnable) {
        Handler handler = mainHandler;
        if (handler == null || runnable == null || !isTaskCurrent(state)) {
            return;
        }
        handler.post(() -> {
            if (isResultValidOnMain(state, validationFlags)) {
                runnable.run();
            }
        });
    }

    private boolean isResultValidOnMain(TaskState state, int validationFlags) {
        if (!isTaskCurrent(state)) {
            return false;
        }
        RequestSnapshot snapshot = state.snapshot;
        if (snapshot == null) {
            return true;
        }
        return snapshot.isEditorStateValid(validationFlags);
    }

    private boolean isTaskCurrent(TaskState state) {
        if (state == null || state.token.isCancellationRequested) {
            return false;
        }
        RequestSnapshot snapshot = state.snapshot;
        if (snapshot != null && snapshot.sessionId != sessionId) {
            return false;
        }
        if (!state.latestOnly) {
            return true;
        }
        synchronized (taskLock) {
            Long latestGeneration = latestGenerations.get(state.key);
            return latestGeneration != null && latestGeneration == state.generation;
        }
    }

    private void cancelKeys(String... keys) {
        Handler handler = workerHandler;
        if (handler == null || keys == null) {
            return;
        }
        List<TaskState> states = new ArrayList<>();
        synchronized (taskLock) {
            for (String key : keys) {
                TaskState state = latestTasks.remove(key);
                if (state != null) {
                    states.add(state);
                }
            }
        }
        for (TaskState state : states) {
            cancelState(state, handler);
        }
    }

    private void cancelAllTasks() {
        Handler handler = workerHandler;
        if (handler == null) {
            return;
        }
        List<TaskState> states;
        TaskState runningState;
        synchronized (taskLock) {
            states = new ArrayList<>(latestTasks.values());
            latestTasks.clear();
            runningState = runningTask;
            documentSyncVersions.clear();
        }
        for (TaskState state : states) {
            cancelState(state, handler);
        }
        cancelState(runningState, handler);
    }

    private boolean yieldUntilDocumentSynced(TaskState state, TaskRunner runner) {
        if (!shouldWaitForDocumentSync(state)) {
            return false;
        }
        if (state.syncRetryCount >= DOCUMENT_SYNC_RETRY_LIMIT) {
            return false;
        }
        Handler handler = workerHandler;
        if (handler == null) {
            return false;
        }
        state.syncRetryCount++;
        Runnable runnable = () -> runTask(state, runner);
        Message message = Message.obtain(handler, runnable);
        message.obj = state;
        handler.sendMessage(message);
        return true;
    }

    private boolean shouldWaitForDocumentSync(TaskState state) {
        if (state == null || !state.requiresSyncedDocument) {
            return false;
        }
        RequestSnapshot snapshot = state.snapshot;
        if (snapshot == null || snapshot.virtualFile == null) {
            return false;
        }
        synchronized (taskLock) {
            Integer syncedVersion = documentSyncVersions.get(keyUri(snapshot.virtualFile));
            return syncedVersion != null && syncedVersion < snapshot.contentVersion;
        }
    }

    private void markDocumentSyncPending(RequestSnapshot snapshot) {
        if (snapshot == null || snapshot.virtualFile == null) {
            return;
        }
        synchronized (taskLock) {
            documentSyncVersions.putIfAbsent(keyUri(snapshot.virtualFile), -1);
        }
    }

    private void markDocumentSynced(RequestSnapshot snapshot) {
        if (snapshot == null || snapshot.virtualFile == null) {
            return;
        }
        synchronized (taskLock) {
            String key = keyUri(snapshot.virtualFile);
            Integer syncedVersion = documentSyncVersions.get(key);
            if (syncedVersion == null || syncedVersion < snapshot.contentVersion) {
                documentSyncVersions.put(key, snapshot.contentVersion);
            }
        }
    }

    private void cancelState(TaskState state, Handler handler) {
        if (state == null || !state.cancellable) {
            return;
        }
        handler.removeCallbacksAndMessages(state);
        state.token.cancel();
    }

    private void closeWorkerThread() {
        HandlerThread thread = workerThread;
        if (thread != null) {
            cancelAllTasks();
            thread.quitSafely();
        }
        workerThread = null;
        workerHandler = null;
    }

    private LanguageEngine getEngine(Editor editor) {
        if (editor == null || languageManager == null) {
            return null;
        }
        return languageManager.getEngine(editor.getLanguage());
    }

    private String keyForEditor(String kind, Editor editor) {
        return kind + ":" + System.identityHashCode(editor);
    }

    private String keyForEditorFile(String kind, Editor editor) {
        return kind + ":" + System.identityHashCode(editor) + ":" + keyUri(editor == null ? null : editor.getVirtualFile());
    }

    private String keyForVirtualFile(String kind, VirtualFile virtualFile) {
        return kind + ":" + keyUri(virtualFile);
    }

    private String keyUri(VirtualFile virtualFile) {
        if (virtualFile == null) {
            return "null";
        }
        try {
            URI uri = virtualFile.asURI();
            return uri == null ? "null" : uri.toString();
        } catch (Throwable ignore) {
            return "null";
        }
    }

    private String getPartial(String line, int column) {
        int start = column;
        while (start > 0 && Character.isJavaIdentifierPart(line.charAt(start - 1))) {
            start--;
        }
        return line.substring(start, column);
    }

    private static Range copyRange(Range range) {
        if (range == null) {
            return null;
        }
        return new Range(copyPosition(range.start), copyPosition(range.end));
    }

    private static Position copyPosition(Position position) {
        if (position == null) {
            return null;
        }
        return new Position(position);
    }

    public interface RequestCallback<T> {
        void onResult(T result);
    }

    public interface RequestCallback2<P, T> {
        void onResult(P provider, T result);
    }

    private interface TaskRunner {
        void run(TaskState state);
    }

    private interface ContextAction {
        void accept(LanguageContext context);
    }

    private static class TaskSpec {
        final String key;
        final TaskPriority priority;
        final RequestSnapshot snapshot;
        final long delayMillis;
        final boolean latestOnly;
        final boolean cancellable;
        final boolean requiresSyncedDocument;
        final TaskRunner runner;

        private TaskSpec(String key, TaskPriority priority, RequestSnapshot snapshot,
                         long delayMillis, boolean latestOnly, boolean cancellable,
                         boolean requiresSyncedDocument, TaskRunner runner) {
            this.key = key;
            this.priority = priority;
            this.snapshot = snapshot;
            this.delayMillis = delayMillis;
            this.latestOnly = latestOnly;
            this.cancellable = cancellable;
            this.requiresSyncedDocument = requiresSyncedDocument;
            this.runner = runner;
        }

        static TaskSpec latest(String key, TaskPriority priority, RequestSnapshot snapshot,
                               long delayMillis, TaskRunner runner) {
            return latest(key, priority, snapshot, delayMillis, true, runner);
        }

        static TaskSpec latest(String key, TaskPriority priority, RequestSnapshot snapshot,
                               long delayMillis, boolean requiresSyncedDocument, TaskRunner runner) {
            return new TaskSpec(key, priority, snapshot, delayMillis, true, true, requiresSyncedDocument, runner);
        }

        static TaskSpec unique(String keyPrefix, RequestSnapshot snapshot, TaskRunner runner) {
            return new TaskSpec(
                    keyPrefix + ":" + System.nanoTime(),
                    TaskPriority.NORMAL,
                    snapshot,
                    0L,
                    false,
                    false,
                    false,
                    runner
            );
        }
    }

    private static class TaskState {
        final String key;
        final RequestSnapshot snapshot;
        final boolean latestOnly;
        final boolean cancellable;
        final boolean requiresSyncedDocument;
        final CancellationToken token = new CancellationToken();
        final long generation;
        int syncRetryCount;

        TaskState(String key, RequestSnapshot snapshot,
                  boolean latestOnly, boolean cancellable,
                  boolean requiresSyncedDocument, long generation) {
            this.key = key;
            this.snapshot = snapshot;
            this.latestOnly = latestOnly;
            this.cancellable = cancellable;
            this.requiresSyncedDocument = requiresSyncedDocument;
            this.generation = generation;
        }
    }

    private static class RequestSnapshot {
        final long sessionId;
        final Editor editor;
        final VirtualFile virtualFile;
        final URI uri;
        final int contentVersion;
        final Position cursorPosition;
        final DocumentRange cursorRange;
        final String languageId;

        RequestSnapshot(long sessionId, Editor editor, VirtualFile virtualFile, URI uri, int contentVersion,
                        Position cursorPosition, DocumentRange cursorRange, String languageId) {
            this.sessionId = sessionId;
            this.editor = editor;
            this.virtualFile = virtualFile;
            this.uri = uri;
            this.contentVersion = contentVersion;
            this.cursorPosition = cursorPosition;
            this.cursorRange = cursorRange;
            this.languageId = languageId;
        }

        static RequestSnapshot capture(long sessionId, Editor editor) {
            if (editor == null) {
                return new RequestSnapshot(sessionId, null, null, null, 0, null, null, null);
            }
            VirtualFile virtualFile = null;
            URI uri = null;
            int contentVersion = 0;
            Position cursorPosition = null;
            DocumentRange cursorRange = null;
            String languageId = null;
            try {
                virtualFile = editor.getVirtualFile();
                if (virtualFile != null) {
                    uri = virtualFile.asURI();
                }
                contentVersion = editor.getContentVersion();
                cursorPosition = copyPosition(editor.getCursorPosition());
                DocumentRange range = editor.getCursorDocumentRange();
                if (range != null) {
                    cursorRange = new DocumentRange(virtualFile, copyRange(range.range));
                }
                if (editor.getLanguage() != null) {
                    languageId = editor.getLanguage().getId();
                }
            } catch (Throwable ignore) {
            }
            return new RequestSnapshot(
                    sessionId,
                    editor,
                    virtualFile,
                    uri,
                    contentVersion,
                    cursorPosition,
                    cursorRange,
                    languageId
            );
        }

        DocumentPosition documentPosition() {
            return new DocumentPosition(virtualFile, copyPosition(cursorPosition));
        }

        DocumentRange documentRange() {
            if (cursorRange == null) {
                return new DocumentRange(virtualFile, null);
            }
            return new DocumentRange(virtualFile, copyRange(cursorRange.range));
        }

        boolean isEditorStateValid(int validationFlags) {
            if (editor == null) {
                return true;
            }
            try {
                if ((validationFlags & VALIDATE_VERSION) != 0
                        || (validationFlags & VALIDATE_CURSOR) != 0) {
                    VirtualFile currentFile = editor.getVirtualFile();
                    URI currentUri = currentFile == null ? null : currentFile.asURI();
                    if (!equalsUri(uri, currentUri)) {
                        return false;
                    }
                }
                if ((validationFlags & VALIDATE_VERSION) != 0
                        && editor.getContentVersion() != contentVersion) {
                    return false;
                }
                if ((validationFlags & VALIDATE_CURSOR) != 0) {
                    Position currentPosition = editor.getCursorPosition();
                    return cursorPosition != null
                            && currentPosition != null
                            && currentPosition.line == cursorPosition.line
                            && currentPosition.character == cursorPosition.character;
                }
                return true;
            } catch (Throwable ignore) {
                return false;
            }
        }

        private static boolean equalsUri(URI first, URI second) {
            if (first == null) {
                return second == null;
            }
            return first.equals(second);
        }
    }

    private final ProjectFileEvent projectFileEvent = new ProjectFileEvent() {
        @Override
        public void beforeRenaming(VirtualFile virtualFile) {
        }

        @Override
        public void afterRenaming(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
            submitForEachContext(context -> context.didRenameWorkspaceFile(oldVirtualFile, newVirtualFile));
        }

        @Override
        public void beforeCreation(VirtualFile parent, String filename) {
        }

        @Override
        public void afterCreation(VirtualFile parent, VirtualFile virtualFile) {
            submitForEachContext(context -> context.didCreateWorkspaceFile(virtualFile));
        }

        @Override
        public void beforeDeletion(VirtualFile virtualFile) {
        }

        @Override
        public void afterDeletion(VirtualFile virtualFile) {
            submitForEachContext(context -> context.didDeleteWorkspaceFile(virtualFile));
        }
    };

    private final WindowEvent windowEvent = new WindowEvent() {
        @Override
        public void onWindowCreate(Window window, VirtualFile virtualFile) {
        }

        @Override
        public void onWindowAdd(Window window) {
        }

        @Override
        public void onWindowSelect(Window window) {
        }

        @Override
        public void onWindowRemove(Window window) {
            if (!(window instanceof Editor)) {
                return;
            }
            LanguageEngine engine = getEngine((Editor) window);
            if (engine == null || engine.getContext() == null) {
                return;
            }
            LanguageContext context = engine.getContext();
            VirtualFile virtualFile = window.getVirtualFile();
            submitContextTask(() -> context.didCloseDocument(virtualFile));
        }

        @Override
        public void onSave(Windows windows, boolean projectIsClosed) {
            if (projectIsClosed) {
                return;
            }
            for (Window window : windows.getWindowList()) {
                if (!(window instanceof Editor)) {
                    continue;
                }
                LanguageEngine engine = getEngine((Editor) window);
                if (engine == null || engine.getContext() == null) {
                    continue;
                }
                LanguageContext context = engine.getContext();
                VirtualFile virtualFile = window.getVirtualFile();
                submitContextTask(() -> context.didSaveDocument(virtualFile));
            }
        }
    };
}
