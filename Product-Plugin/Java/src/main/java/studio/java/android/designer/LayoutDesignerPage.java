package studio.java.android.designer;

import static android.app.Activity.RESULT_OK;

import android.os.Bundle;

import com.rapid.android.ui.app.SimplePluginPage;
import com.rapid.android.ui.widget.designer.LayoutDesignerView;
import com.rapid.api.component.designer.OperationBar;

public class LayoutDesignerPage extends SimplePluginPage {
    private LayoutDesignerView designerView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        setActionBarEnabled(false);
        this.designerView = new LayoutDesignerView(this);
        setContentView(designerView);
        initDesigner();
    }

    @Override
    public boolean onBack() {
        setResult(RESULT_OK);
        return super.onBack();
    }

    private void initDesigner() {
        designerView.setElementProvider(new AndroidWidgetProvider());
        OperationBar operationBar = designerView.getOperationBar();
        operationBar.addButton("上移", v -> {
        });
        operationBar.addButton("下移", v -> {
        });
        operationBar.addButton("复制", v -> {
        });
        operationBar.addButton("粘贴", v -> {
        });
    }

}
