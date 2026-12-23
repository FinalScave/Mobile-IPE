package com.qiplat.develop.page.main.project

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Pair
import android.view.View
import android.widget.Toast
import com.qiplat.develop.R
import com.qiplat.develop.databinding.FragmentMainProjectBinding
import com.qiplat.develop.framework.project.base.ProjectUtils
import com.qiplat.develop.framework.project.menu.BackupProjectMenuAction
import com.qiplat.develop.framework.project.menu.DeleteProjectMenuAction
import com.qiplat.develop.framework.project.menu.RenameProjectMenuAction
import com.qiplat.develop.framework.project.menu.ShareProjectMenuAction
import com.qiplat.develop.page.getViewModel
import com.qiplat.develop.page.module.search.Search
import com.qiplat.develop.viewmodel.project.ProjectListViewModel
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog
import com.qiplat.open.ui.widget.menu.QiPopupMenu
import com.rapid.android.ui.app.BindingFragment
import com.rapid.android.ui.app.RapidActivity
import com.rapid.android.ui.lifecycle.ListObserver
import com.rapid.android.ui.widget.menu.MenuItem
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.intent.RequestCode
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.api.framework.project.ProjectActionKeys
import com.rapid.api.framework.project.ProjectDataKeys
import com.rapid.api.framework.project.menu.ProjectMenuAction
import com.rapid.api.framework.project.primary.ProjectImportingCallback
import com.rapid.api.kotlin.execSafe
import com.rapid.api.kotlin.runSafeBlocking
import com.rapid.api.kotlin.runSafeUI
import com.rapid.api.project.Project
import com.rapid.api.project.ProjectManager
import com.rapid.api.project.preview.DefaultProjectPreview
import com.rapid.api.project.preview.ProjectPreview
import com.rapid.framework.Rapid
import com.rapid.util.file.FileUtils
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

class ProjectFragment : BindingFragment<FragmentMainProjectBinding>() {

    private lateinit var viewModel: ProjectListViewModel
    private val backupProjectMenuAction = BackupProjectMenuAction()
    private val shareProjectMenuAction = ShareProjectMenuAction()
    private val deleteProjectMenuAction = DeleteProjectMenuAction()
    private val renameProjectMenuAction = RenameProjectMenuAction()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        this.viewModel = getViewModel<ProjectListViewModel>()
        binding.projectList.setEmptyView(binding.projectEmpty)
        binding.projectSearchBar.setOnClickListener {
            (requireActivity() as RapidActivity)
                .mStartActivity(
                    Intent(requireContext(), Search::class.java),
                    Pair.create(binding.projectSearchBar, "search_bar")
                )
        }

        getProjectFramework().apply {
            scanProjectPreviews()
            viewModel.projectPreviews.value = projectPreviews
            initProjectList()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }
        if (requestCode == RequestCode.ENTER_PROJECT) {
            refresh()
        } else if (requestCode == RequestCode.CREATE_PROJECT) {
            if (data != null) {
                val path = data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT)
                if (path != null) {
                    insertProjectToFront(File(path))
                }
            }
        } else if (requestCode == RequestCode.SELECT_PROJECT_IMPORT) {
            if (data != null) {
                val path = data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT)
                if (path != null) {
                    importProject(path)
                }
            }
        }
    }

    private fun initProjectList() {
        val columnCount = sharedPreferences.getInt(AppSettingKeys.PROJECT_DISPLAY_COLUMN_COUNT, 2)
        binding.projectList.setColumnCount(columnCount)

        binding.projectList.setOnItemClickListener { preview, manager ->
            openProject(manager, preview)
        }

        binding.projectList.setOnItemLongClickListener { preview, manager, view ->
            showProjectOperationMenu(manager, preview, view)
        }

        withState(viewModel.projectPreviews, object : ListObserver<ProjectPreview> {
            override fun onChanged(value: MutableList<ProjectPreview>?) {
                binding.projectList.setProjectPreviews(value)
            }

            override fun onAddElement(index: Int, element: ProjectPreview?) {
                binding.projectList.addProject(index, element)
            }

            override fun onRemoveElement(index: Int, element: ProjectPreview?) {
                binding.projectList.removeProject(element)
            }
        })
    }

    private fun openProject(
        manager: ProjectManager<*>?,
        preview: ProjectPreview
    ) {
        if (manager == null) {
            Toast.makeText(
                context,
                context?.getString(R.string.tip_manager_not_found, preview.type),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val project = manager.newProject()
            if (preview is DefaultProjectPreview) {
                project.projectDir = preview.projectDir
            }
            Rapid.getInstance().performAction2(
                ProjectActionKeys.OPEN_PROJECT,
                project,
                manager
            )
        }
    }

    private fun showProjectOperationMenu(
        manager: ProjectManager<*>,
        preview: ProjectPreview,
        view: View?
    ) {
        val project = manager.newProject()
        if (preview is DefaultProjectPreview) {
            project.projectDir = preview.projectDir
        }
        putData(ProjectDataKeys.PROJECT, project)
        putData(ProjectDataKeys.PROJECT_MANAGER, manager)

        val menu = QiPopupMenu(requireContext()).apply {
            addItem(MenuItem.fromAction(backupProjectMenuAction))
            addItem(MenuItem.fromAction(shareProjectMenuAction))
            addItem(MenuItem.fromAction(deleteProjectMenuAction))
            addItem(MenuItem.fromAction(renameProjectMenuAction))
        }
        val menuRegistry = manager.menuRegistry
        menuRegistry?.let {
            it.all.onEach { action ->
                if (action.isEnabled(project)) {
                    menu.addItem(MenuItem.fromAction(action))
                }
            }
        }
        menu.setOnMenuItemClickListener { item ->
            when (item.id) {
                ProjectMenuAction.ID_BACKUP -> {
                    backupProjectMenuAction.perform(project)
                }
                ProjectMenuAction.ID_SHARE -> {
                    shareProjectMenuAction.perform(project)
                }
                ProjectMenuAction.ID_DELETE -> {
                    deleteProject(preview, manager, project, deleteProjectMenuAction)
                }
                ProjectMenuAction.ID_RENAME -> {
                    renameProject(preview, manager, project, renameProjectMenuAction)
                }
                else -> {
                    menuRegistry?.getMenuAction(item.id)?.execSafe {
                        it.perform(project)
                    }
                }
            }
        }.atView(view).show()
    }

    private fun refresh() {
        binding.projectList.forceRefresh()
    }

    private fun addProject(project: DefaultProjectPreview) {
        viewModel.projectPreviews.addElement(project)
    }

    private fun insertProjectToFront(projectDir: File) {
        try {
            val project = DefaultProjectPreview(projectDir)
            viewModel.projectPreviews.insertElement(0, project)
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    private fun importProject(path: String) {
        val activity = requireActivity() as RapidActivity
        activity.mSetProgressVisibility(true)
        ProjectUtils.loadBackup(
            activity,
            path,
            object :
                ProjectImportingCallback {
                override fun onSuccess(project: DefaultProjectPreview) {
                    activity.runOnUiThread {
                        activity.mSetProgressVisibility(false)
                        Toast.makeText(
                            activity,
                            R.string.tip_import_project_success,
                            Toast.LENGTH_SHORT
                        ).show()
                        addProject(project)
                    }
                }

                override fun onFailure() {
                    activity.runOnUiThread {
                        Toast.makeText(
                            activity,
                            R.string.tip_import_project_fail,
                            Toast.LENGTH_LONG
                        ).show()
                        activity.mSetProgressVisibility(false)
                    }
                }
            })
    }

    private fun deleteProject(
        preview: ProjectPreview,
        manager: ProjectManager<*>,
        project: Project?,
        deleteProjectMenuAction: DeleteProjectMenuAction
    ) {
        val dialog = QiBottomDialog.make(requireContext())
        dialog.setTitle(R.string.dialog_delete_bottom_title)
        dialog.setContent(R.string.dialog_delete_bottom_message)
        dialog.setPositiveButton(R.string.text_ok) {
            dialog.dismiss()
            val loadingDialog = QiLoadingDialog.make(requireContext())
            loadingDialog.setTitle(R.string.dialog_delete_loading_title)
            loadingDialog.setCancelable(false)
            loadingDialog.setTipText(getString(R.string.dialog_delete_loading_message, project?.name))
            runSafeBlocking {
                deleteProjectMenuAction.perform(project)
                runSafeUI(context as Activity) {
                    loadingDialog.dismiss()
                    viewModel.projectPreviews.removeElement(preview)
                    Toast.makeText(context, R.string.tip_project_delete_success, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun renameProject(
        preview: ProjectPreview,
        manager: ProjectManager<*>,
        project: Project?,
        renameProjectMenuAction: RenameProjectMenuAction
    ) {
        val dialog = QiBottomTextInputDialog.make(requireContext())
        dialog.setTitle(R.string.dialog_rename_bottom_title)
        dialog.setText(project?.name ?: "")
        dialog.setInputTitle(R.string.dialog_rename_bottom_message)
        dialog.setPositiveButton("确认修改",View.OnClickListener {
            if (dialog.getText().equals(project?.name ?: "")){
                dialog.dismiss()
            }else{
                runSafeBlocking {
                    val oldProjectPath = project?.projectDir?.path.toString()
                    val newProjectPath = project?.projectDir?.parent.toString() + "/" + dialog.getText()
                    if (File(newProjectPath).exists()){
                        runSafeUI(context as Activity) {
                            Toast.makeText(context, "工程名称已存在", Toast.LENGTH_SHORT).show()
                        }
                    }else{
                        File(oldProjectPath).renameTo(File(newProjectPath))
                        val propertyFile = File(newProjectPath, Project.FILE_PROPERTY)
                        val json = JSONObject(FileUtils.readFile(propertyFile))
                        if (json.has("project_name")){
                            json.put("project_name",dialog.getText());
                        }else{
                            json.put(Project.NAME,dialog.getText())
                        }
                        FileUtils.writeFile(json.toString(4),propertyFile)
                        runSafeUI(context as Activity){
                            dialog.dismiss()
                            renameProjectMenuAction.perform(project)
                            viewModel.projectPreviews.removeElement(preview)
                            insertProjectToFront(File(newProjectPath))
                            Toast.makeText(activity, R.string.tip_project_rename_success, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }
}