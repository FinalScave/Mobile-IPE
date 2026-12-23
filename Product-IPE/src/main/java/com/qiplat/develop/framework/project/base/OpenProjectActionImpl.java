package com.qiplat.develop.framework.project.base;

import android.app.Activity;
import android.content.Intent;
import android.os.RemoteException;
import android.widget.Toast;

import com.qiplat.develop.App;
import com.qiplat.develop.R;
import com.qiplat.develop.page.project.domain.AbstractPreheating;
import com.qiplat.develop.page.project.domain.Domain;
import com.qiplat.develop.page.project.domain.Domain2;
import com.qiplat.develop.page.project.domain.Domain3;
import com.qiplat.develop.page.project.domain.Preheating2;
import com.qiplat.develop.page.project.domain.Preheating3;
import com.rapid.api.component.page.AnimActionablePage;
import com.rapid.api.ext.framework.BaseAction;
import com.rapid.api.framework.common.intent.RequestCode;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.primary.OpenProjectAction;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.Rapid;
import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** @noinspection unchecked*/
public class OpenProjectActionImpl extends BaseAction implements OpenProjectAction {

    private final static String[] DOMAIN_CLASS_NAMES = {
            Domain.class.getSimpleName(),
            Domain2.class.getSimpleName(),
            Domain3.class.getSimpleName()
    };

    @Override
    public void perform(Project project, ProjectManager<?> projectManager) {
        openDomain1(project, projectManager);
        /*List<OpenedProjectBean> openedProjects = null;
        try {
            if (App.multiProjectService != null) {
                openedProjects = App.multiProjectService.getOpenedProjects();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        if (openedProjects == null) {
            openDomain1(project, projectManager);
        } else {
            String domainClass = availableDomain(openedProjects);
            if (StringUtils.isEqual(domainClass, DOMAIN_CLASS_NAMES[0])) {
                openDomain1(project, projectManager);
            } else if (StringUtils.isEqual(domainClass, DOMAIN_CLASS_NAMES[1])) {
                preheatThenGotoDomain(Preheating2.class, project, projectManager);
            } else if (StringUtils.isEqual(domainClass, DOMAIN_CLASS_NAMES[2])) {
                preheatThenGotoDomain(Preheating3.class, project, projectManager);
            } else {
                String openLimitedTip =
                        getActivity().getString(R.string.tip_open_project_limit, DOMAIN_CLASS_NAMES.length);
                Toast.makeText(getActivity(), openLimitedTip, Toast.LENGTH_SHORT).show();
            }
        }*/
    }

    /*private String availableDomain(List<OpenedProjectBean> beans) {
        List<String> names = new ArrayList<>(Arrays.asList(DOMAIN_CLASS_NAMES));
        for (OpenedProjectBean bean : beans) {
            for (String domainClassName : DOMAIN_CLASS_NAMES) {
                if (StringUtils.isEqual(bean.klass, domainClassName)) {
                    names.remove(domainClassName);
                }
            }
        }
        if (names.isEmpty()) {
            return null;
        }
        return names.get(0);
    }*/

    private void openDomain1(Project project, ProjectManager<?> projectManager) {
        Rapid.getInstance().putData(
                ProjectDataKeys.PROJECT, project
        );
        Rapid.getInstance().putData(
                ProjectDataKeys.PROJECT_MANAGER, projectManager
        );
        project.setLastModified(System.currentTimeMillis());
        Activity activity = getActivity();
        Intent intent = new Intent(activity, Domain.class);
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mStartActivityForResult(intent, RequestCode.ENTER_PROJECT);
        } else {
            activity.startActivityForResult(intent, RequestCode.ENTER_PROJECT);
        }
    }

    private void preheatThenGotoDomain(
            Class<? extends AbstractPreheating> splashClass, Project project, ProjectManager<?> projectManager) {
        Activity activity = getActivity();
        Intent intent = new Intent(activity, splashClass);
        //intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(KEY_PROJECT_TYPE_ID, projectManager.getIdentifier());
        intent.putExtra(KEY_PROJECT_PATH, project.getProjectDir().getPath());
        if (activity instanceof AnimActionablePage) {
            ((AnimActionablePage) activity).mStartActivityForResult(intent, RequestCode.ENTER_PROJECT);
        } else {
            activity.startActivityForResult(intent, RequestCode.ENTER_PROJECT);
        }
    }
}
