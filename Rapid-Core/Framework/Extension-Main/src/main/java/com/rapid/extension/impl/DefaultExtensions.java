package com.rapid.extension.impl;

import com.rapid.api.Platform;
import com.rapid.extension.impl.point.common.AppThemePoint;
import com.rapid.extension.impl.point.common.CommandPoint;
import com.rapid.extension.impl.point.common.DataBeanPoint;
import com.rapid.extension.impl.point.common.HyperLinkInterceptorPoint;
import com.rapid.extension.impl.point.common.IconPoint;
import com.rapid.extension.impl.point.common.IntentLaunchHandlerPoint;
import com.rapid.extension.impl.point.common.LogReceiverEventPoint;
import com.rapid.extension.impl.point.common.SearchEnginePoint;
import com.rapid.extension.impl.point.common.ServicePoint;
import com.rapid.extension.impl.point.common.SettingsBuilderPoint;
import com.rapid.extension.impl.point.common.SystemReceiverEventPoint;
import com.rapid.extension.impl.point.domain.DomainEditMenuPoint;
import com.rapid.extension.impl.point.domain.DomainMenuPoint;
import com.rapid.extension.impl.point.domain.EditorCodeMenuPoint;
import com.rapid.extension.impl.point.domain.EditorColorConfigPoint;
import com.rapid.extension.impl.point.domain.EditorTextMenuPoint;
import com.rapid.extension.impl.point.domain.EditorThemePoint;
import com.rapid.extension.impl.point.domain.ToolPageFactoryPoint;
import com.rapid.extension.impl.point.domain.WindowEventPoint;
import com.rapid.extension.impl.point.domain.WindowFactoryPoint;
import com.rapid.extension.impl.point.domain.WindowTabMenuPoint;
import com.rapid.extension.impl.point.project.ComponentFactoryPoint;
import com.rapid.extension.impl.point.project.CreateProjectOptionPoint;
import com.rapid.extension.impl.point.project.FileMenuPoint;
import com.rapid.extension.impl.point.project.LanguageEnginePoint;
import com.rapid.extension.impl.point.project.LanguageFactoryPoint;
import com.rapid.extension.impl.point.project.OpenWithEditorFileTypePoint;
import com.rapid.extension.impl.point.project.OperatorProviderPoint;
import com.rapid.extension.impl.point.project.PSObjectCreateOptionPoint;
import com.rapid.extension.impl.point.project.PSObjectExpandOptionPoint;
import com.rapid.extension.impl.point.project.PSObjectOpenOptionPoint;
import com.rapid.extension.impl.point.project.ProjectFileEventPoint;
import com.rapid.extension.impl.point.project.ProjectFileUiEventPoint;
import com.rapid.extension.impl.point.project.ProjectLifecycleEventPoint;
import com.rapid.extension.impl.point.project.ProjectManagerPoint;
import com.rapid.extension.impl.point.project.ProjectTemplatePoint;
import com.rapid.extension.impl.point.project.ToolchainPoint;
import com.rapid.framework.extension.ExtensionManager;

public final class DefaultExtensions {
    public static void registerDefaults() {
        ExtensionManager extensionManager = Platform.getExtensionManager();
        //Common
        extensionManager.registerExtensionPoint(new ServicePoint());
        extensionManager.registerExtensionPoint(new DataBeanPoint());
        extensionManager.registerExtensionPoint(new CommandPoint());
        extensionManager.registerExtensionPoint(new SearchEnginePoint());
        extensionManager.registerExtensionPoint(new IntentLaunchHandlerPoint());
        extensionManager.registerExtensionPoint(new SettingsBuilderPoint());
        extensionManager.registerExtensionPoint(new AppThemePoint());
        extensionManager.registerExtensionPoint(new IconPoint());
        extensionManager.registerExtensionPoint(new LogReceiverEventPoint());
        extensionManager.registerExtensionPoint(new SystemReceiverEventPoint());
        extensionManager.registerExtensionPoint(new HyperLinkInterceptorPoint());
        //Domain
        extensionManager.registerExtensionPoint(new DomainMenuPoint());
        extensionManager.registerExtensionPoint(new DomainEditMenuPoint());
        extensionManager.registerExtensionPoint(new WindowTabMenuPoint());
        extensionManager.registerExtensionPoint(new EditorCodeMenuPoint());
        extensionManager.registerExtensionPoint(new EditorTextMenuPoint());
        extensionManager.registerExtensionPoint(new EditorThemePoint());
        extensionManager.registerExtensionPoint(new EditorColorConfigPoint());
        extensionManager.registerExtensionPoint(new ToolPageFactoryPoint());
        extensionManager.registerExtensionPoint(new WindowEventPoint());
        extensionManager.registerExtensionPoint(new WindowFactoryPoint());
        //Project
        extensionManager.registerExtensionPoint(new LanguageFactoryPoint());
        extensionManager.registerExtensionPoint(new LanguageEnginePoint());
        extensionManager.registerExtensionPoint(new OperatorProviderPoint());
        extensionManager.registerExtensionPoint(new CreateProjectOptionPoint());
        extensionManager.registerExtensionPoint(new FileMenuPoint());
        extensionManager.registerExtensionPoint(new ProjectFileEventPoint());
        extensionManager.registerExtensionPoint(new ProjectFileUiEventPoint());
        extensionManager.registerExtensionPoint(new ProjectLifecycleEventPoint());
        extensionManager.registerExtensionPoint(new ProjectManagerPoint());
        extensionManager.registerExtensionPoint(new ProjectTemplatePoint());
        extensionManager.registerExtensionPoint(new PSObjectCreateOptionPoint());
        extensionManager.registerExtensionPoint(new PSObjectExpandOptionPoint());
        extensionManager.registerExtensionPoint(new PSObjectOpenOptionPoint());
        extensionManager.registerExtensionPoint(new OpenWithEditorFileTypePoint());
        extensionManager.registerExtensionPoint(new ComponentFactoryPoint());
        extensionManager.registerExtensionPoint(new ToolchainPoint());
    }
}
