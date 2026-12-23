package studio.java.android.page.structure.tab;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.rapid.api.project.structure.PSExpandableObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.android.ui.widget.tree.ProjectStructureView;
import com.rapid.api.project.structure.TreeNode;

import studio.java.android.page.structure.data.PSModule;
import studio.java.android.project.AndroidProject;
import studio.java.api.project.JavaProject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class DependencyTab extends TabItem {
    private ProjectStructureView treeView;
    private List<TreeNode<PSObject>> modules = new ArrayList<>();

    public DependencyTab(AndroidProject project) {
        super(project);
    }

    @Override
    public View getDisplayView(Context context) {
        treeView = new ProjectStructureView(context);
        treeView.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );
        initEvents(treeView);
        reloadData();
        treeView.updateRootNodes(modules);
        return treeView;
    }

    private void initEvents(ProjectStructureView treeView) {
        treeView.setNodeDataProvider(new ProjectStructureView.NodeDataProvider() {
            @Override
            public void prepare(@NonNull TreeNode<? extends PSObject> node) {
            }

            @Override
            public boolean isExpandable(@NonNull TreeNode<? extends PSObject> node) {
                return node.getSource().isExpandable();
            }

            @Override
            public boolean useCache(@NonNull TreeNode<? extends PSObject> node) {
                return false;
            }

            @Override
            public boolean sortChildren(@NonNull TreeNode<? extends PSObject> node) {
                return false;
            }

            @Override
            public List<? extends PSObject> listChildren(@NonNull TreeNode<? extends PSObject> node) {
                if (node instanceof PSExpandableObject) {
                    return ((PSExpandableObject) node).getChildren(null);
                }
                return null;
            }
        });
    }

    @Override
    public int getId() {
        return 0;
    }

    @Override
    public String getText() {
        return "项目依赖";
    }

    @Override
    public void reloadData() {
        modules.clear();
        Collection<JavaProject> subProjects = getProject().getSubProjects();
        if (subProjects == null) {
            return;
        }
        for (JavaProject subProject : subProjects) {
            PSModule module = new PSModule(subProject);
            modules.add(new TreeNode<>(module));
        }
    }
}
