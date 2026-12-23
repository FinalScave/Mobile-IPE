package com.rapid.program.impl.manager;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;
import com.rapid.api.lang.Language;
import com.rapid.api.framework.domain.DomainEventKeys;
import com.rapid.api.framework.domain.window.WindowEvent;
import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.program.impl.activation.BeanShellInterpreter;
import com.rapid.framework.program.activation.Determiner;
import com.rapid.framework.program.activation.Interpreter;
import com.rapid.program.impl.activation.OnInitDeterminer;
import com.rapid.program.impl.activation.OnLanguageDeterminer;
import com.rapid.program.impl.activation.OnProjectDeterminer;

/**
 * 基于事件的插件懒加载激活器
 */
public final class OnEventActivator {
    //private final List<DecisionMaker> decisionMakers = new ArrayList<>();
    private Determiner onInitDeterminer = new OnInitDeterminer();
    private Determiner onProjectDeterminer = new OnProjectDeterminer();
    private Determiner onLanguageDeterminer = new OnLanguageDeterminer();
    private Interpreter bshInterpreter = new BeanShellInterpreter();

    public OnEventActivator() {
        registerOnProjectEvent();
        registerOnLanguageEvent();
    }

    /*public void addDecisionMaker(DecisionMaker decisionMaker) {
        decisionMakers.add(decisionMaker);
    }

    public DecisionMaker findDecisionMaker(String onEventName) {
        for (DecisionMaker decisionMaker : decisionMakers) {
            if (decisionMaker.getEventName().equals(onEventName)) {
                return decisionMaker;
            }
        }
        return null;
    }*/

    private void registerOnProjectEvent() {
        Platform.getFramework().addEvent(ProjectEventKeys.LIFECYCLE, new ProjectLifecycleEvent() {
            @Override
            public void beforeLoadingProject(Project project, ProjectManager<?> manager) {
                bshInterpreter.unsetAllVariables();
                bshInterpreter.setVariable("project", project);
                bshInterpreter.setVariable("projectManager", manager);
                bshInterpreter.setVariable("typeId", manager.getIdentifier());
            }

            @Override
            public void afterLoadingProject(Project project, ProjectManager<?> manager) {

            }

            @Override
            public void onCloseProject(Project project, ProjectManager<?> manager) {

            }
        });
    }

    private void registerOnLanguageEvent() {
        Platform.getFramework().addEvent(DomainEventKeys.WINDOW, new WindowEvent() {
            @Override
            public void onWindowCreate(Window window, VirtualFile virtualFile) {

            }

            @Override
            public void onWindowAdd(Window window) {

            }

            @Override
            public void onWindowSelect(Window window) {
                if (window instanceof Editor) {
                    bshInterpreter.unsetAllVariables();
                    Language language = ((Editor) window).getLanguage();
                    bshInterpreter.setVariable("language", language);
                    bshInterpreter.setVariable("id", language.getId());
                }
            }

            @Override
            public void onWindowRemove(Window window) {

            }

            @Override
            public void onSave(Windows windows, boolean projectIsClosed) {

            }
        });
    }
}
