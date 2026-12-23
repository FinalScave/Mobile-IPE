package studio.java.base.project.file;

import com.rapid.api.component.widget.tree.TreeItemViewHolder;
import com.rapid.api.framework.project.file.ProjectFileUiEvent;
import com.rapid.api.project.DefaultProjectFileManager;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;
import com.rapid.util.android.ContextUtils;

import studio.java.R;
import studio.java.base.project.BaseJavaProject;
import studio.java.base.util.ContextLocal;

public class JavaProjectFileManager<T extends BaseJavaProject>
        extends DefaultProjectFileManager<T> implements ProjectFileUiEvent {
    @Override
    public void onBindView(TreeItemViewHolder holder, TreeNode<PSObject> node) {
        String name = node.getSource().getName();
        if ("src".equals(name)) {
            holder.loadIcon(
                    ContextUtils.getDrawable(
                            ContextLocal.currentContext(),
                            R.drawable.ic_dir_source
                    )
            );
        } else if ("libs".equals(name)) {
            holder.loadIcon(
                    ContextUtils.getDrawable(
                            ContextLocal.currentContext(),
                            R.drawable.ic_dir_library
                    )
            );
        }
    }
}
