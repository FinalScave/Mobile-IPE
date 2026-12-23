package com.qiplat.develop.framework.domain.editor.symbol;

import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.qiplat.develop.R;
import com.rapid.android.ui.widget.dialog.CenterPopupDialog;
import com.rapid.android.ui.widget.editor.QiCodeEditor;
import com.qiplat.develop.framework.domain.editor.location.LocationContentProvider;
import com.qiplat.develop.framework.domain.editor.location.OnLocationPerformListener;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;
import java.util.Map;

public class SymbolsDisplayDialog extends CenterPopupDialog {

    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private QiCodeEditor codeEditor;
    private View confirmButton;
    private SymbolItemAdapter adapter;
    private Map<String, List<SymbolInfo>> symbolMap;
    private LocationContentProvider contentProvider;
    private OnLocationPerformListener listener;
    private VirtualFile openedFile;
    private Location activeLocation;

    public SymbolsDisplayDialog(Context context) {
        super(context);
        initViews(context);
    }

    private void initViews(Context context) {
        View view = View.inflate(context, R.layout.widget_project_code_symbol, null);
        setContent(view);
        this.tabLayout = view.findViewById(R.id.symbol_file_type_tab);
        this.recyclerView = view.findViewById(R.id.symbol_list);
        this.codeEditor = view.findViewById(R.id.symbol_preview);
        this.confirmButton = view.findViewById(R.id.symbol_go);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        this.adapter = new SymbolItemAdapter(R.layout.item_project_code_symbol);
        recyclerView.setAdapter(adapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                List<SymbolInfo> symbols = symbolMap.get(tab.getText().toString());
                adapter.setNewInstance(symbols);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        adapter.setOnLocationClickListener(this::previewOnLocation);
        confirmButton.setOnClickListener(v -> {
            if (activeLocation == null) {
                return;
            }
            listener.onPerformLocation(activeLocation);
        });
    }

    public void setSymbols(Map<String, List<SymbolInfo>> symbolMap) {
        this.symbolMap = symbolMap;
        for (String s : symbolMap.keySet()) {
            addFileTypeTab(s);
        }
        tabLayout.selectTab(tabLayout.getTabAt(0));
    }

    public void setLocationContentProvider(LocationContentProvider contentProvider) {
        this.contentProvider = contentProvider;
    }

    public void setOnLocationPerformListener(OnLocationPerformListener listener) {
        this.listener = listener;
    }

    private void previewOnLocation(Location location) {
        if (contentProvider == null) {
            return;
        }
        // 如果已经打开过一次了就不重复打开了
        if (!location.virtualFile.equals(openedFile)) {
            String text = contentProvider.provideText(location);
            codeEditor.setText(text);
            contentProvider.provideHighlight(codeEditor);
            openedFile = location.virtualFile;
        }
        Position start = location.range.start;
        codeEditor.gotoPosition(start.line, start.character);
        activeLocation = location;
    }

    private void addFileTypeTab(String extension) {
        TabLayout.Tab tab = tabLayout.newTab();
        tab.setText(extension);
        tabLayout.addTab(tab);
    }
}
