package cn.tiecode.foundation.project.file;

import com.rapid.api.component.widget.tree.TreeItemViewHolder;
import com.rapid.api.framework.project.file.ProjectFileUiEvent;
import com.rapid.api.project.structure.PSFile;
import com.rapid.api.project.DefaultProjectFileManager;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.TreeNode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.tiecode.R;
import cn.tiecode.foundation.project.TiecodeProject;

public class TiecodeProjectFileManager<T extends TiecodeProject> extends DefaultProjectFileManager<T>
    implements ProjectFileUiEvent {
    public final static String TIECODE_LIB_NAME = "绳包";
    public final static String TIECODE_SOURCE_SUFFIX = ".t";
    public final static String TIECODE_PRM_SUFFIX = ".prm";

    @Override
    public List<TreeNode<PSObject>> getStructureRoots(T project) {
        List<TreeNode<PSObject>> rootNodes = new ArrayList<>();

        PSFile projectDir = new PSFile(project.getProjectDir());
        TreeNode<PSObject> projectDirNode = new TreeNode<>(projectDir);
        rootNodes.add(projectDirNode);

        File libRootDir = project.getLibRootDir();
        if (libRootDir.exists()) {
            PSFile libDir = new PSFile(libRootDir);
            TreeNode<PSObject> libDirNode = new TreeNode<>(libDir);
            rootNodes.add(libDirNode);
        }
        return rootNodes;
    }

    @Override
    public void onBindView(TreeItemViewHolder holder, TreeNode<PSObject> node) {
        PSObject psObject = node.getSource();
        String name = psObject.getName();
        if (psObject.isDirectory()) {
            if (TIECODE_LIB_NAME.equals(name)) {
                holder.loadIcon(R.drawable.ic_tiecode_lib_dir);
            } else if (!node.isRoot() && TIECODE_LIB_NAME.equals(node.getParent().getSource().getName())) {
                holder.loadIcon(R.drawable.ic_tiecode_lib_source);
            }
        } else if (name.endsWith(TIECODE_SOURCE_SUFFIX)) {
            holder.loadIcon(R.drawable.ic_tiecode_file_source);
        } else if (name.endsWith(TIECODE_PRM_SUFFIX)) {
            holder.loadIcon(R.drawable.ic_tiecode_file_prm);
        }
    }
}
