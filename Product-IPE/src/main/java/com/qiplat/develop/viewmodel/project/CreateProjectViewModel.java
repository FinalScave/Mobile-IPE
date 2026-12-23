package com.qiplat.develop.viewmodel.project;

import android.content.Context;

import androidx.lifecycle.ViewModel;

import com.qiplat.develop.R;
import com.qiplat.develop.framework.project.model.ProjectProperty;
import com.rapid.android.ui.lifecycle.LiveData;
import com.rapid.android.ui.lifecycle.LiveList;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.TypeDescription;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.Template;
import com.rapid.framework.data.form.Form;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.extension.SafeCommand;
import com.rapid.framework.extension.annotation.Import;
import com.rapid.util.TypeUtils;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class CreateProjectViewModel extends ViewModel {
    public enum ProjectCreationState {
        IDLE,
        ERROR_NAME_EMPTY,
        ERROR_NAME_INVALID,
        ERROR_NAME_CONFLICT,
        ERROR_TEMPLATE_EMPTY,
        SUCCEED,
        FAILED
    }

    /**
     * 工程列表
     */
    public LiveList<ProjectManager<?>> projectManagers = new LiveList<>(new ArrayList<>());
    /**
     * 当前选中的项目管理器
     */
    public LiveData<ProjectManager<?>> currentManager = LiveData.createNonNull();
    /**
     * 当前选中的项目模板
     */
    public LiveData<Template<?>> currentTemplate = LiveData.createNonNull();
    /**
     * 工程的创建状态
     */
    public LiveData<ProjectCreationState> creationState = new LiveData<>(ProjectCreationState.IDLE, true);
    public String failedMessage;
    public Project project;
    private int currManagerIndex = -1;
    private ProjectProperty property;

    @Import
    private Context applicationContext;
    @Import
    private ProjectFramework projectFramework;

    public void scanProjectManagers() {
        projectManagers.setValue(projectFramework.getManagers());
    }

    public void selectProjectManager(int index) {
        if (index == currManagerIndex) {
            return;
        }
        currentManager.setValue(projectManagers.getElement(index));
        ProjectManager<?> projectManager = currentManager.getValue();
        if (projectManager.getTemplateCount() < 1) {
            return;
        }
        currManagerIndex = index;
        currentTemplate.setValue(currentManager.getValue().getTemplate(0));
    }

    public void selectProjectTemplate(int index) {
        Template<?> template = currentManager.getValue().getTemplate(index);
        currentTemplate.setValue(template);
    }

    public void createProject(String projectName, Form form) {
        if ("".equals(projectName)) {
            creationState.setValue(ProjectCreationState.ERROR_NAME_EMPTY);
            return;
        }
        if (projectName.indexOf(' ') != -1) {
            creationState.setValue(ProjectCreationState.ERROR_NAME_INVALID);
            return;
        }
        String projectDirPath = Platform.getSystemPath().getPublicPath(PublicPath.PROJECTS);
        File projectDir = new File(projectDirPath, projectName);
        if (projectDir.exists()) {
            creationState.setValue(ProjectCreationState.ERROR_NAME_CONFLICT);
            return;
        } else {
            projectDir.mkdirs();
        }
        if (currentTemplate.isNot(null)) {
            this.property = new ProjectProperty();
            property.name = projectName;
            ProjectManager<?> projectManager = currentManager.getValue();
            TypeDescription typeDescription = projectManager.getTypeDescription();
            property.kind = typeDescription.getConfirmation();
            property.type = typeDescription.getName();
            property.typeId = projectManager.getIdentifier();
            this.project = projectManager.newProject();
            project.setProjectDir(projectDir);
            SafeCommand.exec(currentTemplate.getValue(), obj -> {
                obj.create(TypeUtils.cast(project), form, new Project.OnProjectCreateListener() {
                    @Override
                    public void onSuccess() {
                        try {
                            initProjectProperties(form);
                            creationState.setValue(ProjectCreationState.SUCCEED);
                        } catch (IOException e) {
                            FileUtils.delete(project.getProjectDir());
                            creationState.setValue(ProjectCreationState.FAILED);
                            failedMessage = applicationContext.getString(R.string.tip_create_project_fail1);
                        } catch (JSONException e) {
                            FileUtils.delete(project.getProjectDir());
                            creationState.setValue(ProjectCreationState.FAILED);
                            failedMessage = applicationContext.getString(R.string.tip_create_project_fail2);
                        }
                    }

                    @Override
                    public void onFail(String msg) {
                        FileUtils.delete(project.getProjectDir());
                        creationState.setValue(ProjectCreationState.FAILED);
                        failedMessage = msg;
                    }
                });
            });
        } else {
            creationState.setValue(ProjectCreationState.ERROR_TEMPLATE_EMPTY);
        }
    }

    private void initProjectProperties(Form form) throws IOException, JSONException {
        File propertyFile = new File(project.getProjectDir(), Project.FILE_PROPERTY);
        if (propertyFile.createNewFile()) {
            JSONObject obj = new JSONObject();
            obj.put(Project.NAME, property.name);
            obj.put(Project.KIND, property.kind);
            obj.put(Project.TYPE, property.type);
            obj.put(Project.TYPE_ID, property.typeId);
            if (form != null) {
                for (FormInput formInput : form.getInputs()) {
                    obj.put(formInput.getKey(), formInput.getValue());
                }
            }
            FileUtils.writeFile(obj.toString(4), propertyFile);
        }
    }
}
