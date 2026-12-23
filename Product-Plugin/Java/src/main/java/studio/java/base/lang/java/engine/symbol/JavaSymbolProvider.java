package studio.java.base.lang.java.engine.symbol;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.api.lang.engine.symbol.SymbolProvider;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.framework.vfs.VirtualFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaSymbolProvider extends JavaProvider implements SymbolProvider {
    private static final Logger LOG = Logger.getLogger("JavaSymbolProvider");
    private CompilerService compiler;

    public JavaSymbolProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<DocumentSymbol> documentSymbols(VirtualFile virtualFile, CancellationToken token) {
        //this.compiler = context.compiler();
        return null;
    }

    @Override
    public List<SymbolInfo> workspaceSymbols(String keyword, CancellationToken token) {
        this.compiler = context.compiler();
        return findSymbols(keyword, 50);
    }

    public List<SymbolInfo> findSymbols(String query, int limit) {
        LOG.info(String.format("Searching for `%s`...", query));
        ArrayList<SymbolInfo> result = new ArrayList<SymbolInfo>();
        int checked = 0;
        int parsed = 0;
        for (File file : compiler.search(query)) {
            checked++;
            // Parse the file and check class members for matches
            LOG.info(String.format("...%s contains text matches", file.getName()));
            ParseTask task = compiler.parse(file);
            List<SymbolInfo> symbols = findSymbolsMatching(task, query);
            parsed++;
            // If we confirm matches, add them to the results
            if (symbols.size() > 0) {
                LOG.info(String.format("...found %d occurrences", symbols.size()));
            }
            result.addAll(symbols);
            // If results are full, stop
            if (result.size() >= limit) break;
        }

        return result;
    }

    public List<SymbolInfo> documentSymbols(File file) {
        ParseTask task = compiler.parse(file);
        return findSymbolsMatching(task, "");
    }

    private List<SymbolInfo> findSymbolsMatching(ParseTask task, String query) {
        List<SymbolInfo> found = new ArrayList<>();
        new FindSymbolsMatching(task, query).scan(task.root, found);
        return found;
    }

}
