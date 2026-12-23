package studio.androjs.project.file

import androidx.core.content.ContextCompat
import com.rapid.api.component.widget.tree.TreeItemViewHolder
import com.rapid.api.framework.project.file.ProjectFileUiEvent
import com.rapid.api.project.DefaultProjectFileManager
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import studio.androjs.R
import studio.androjs.project.AndroJsProject
import studio.androjs.util.ContextLocal

class AndroJsProjectFileManager : DefaultProjectFileManager<AndroJsProject>(), ProjectFileUiEvent {
    override fun onBindView(holder: TreeItemViewHolder, node: TreeNode<PSObject>) {
        if (node.source.name.endsWith(".js")) {
            holder.loadIcon(ContextCompat.getDrawable(ContextLocal.currentContext(), R.drawable.ic_js))
        }
    }
}
