package com.qiplat.develop.framework.common.interaction;

import com.rapid.api.Platform;
import com.rapid.api.framework.common.interaction.SearchEngine;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.util.text.StringUtils;
import com.rapid.framework.data.descriptor.HighlightText;
import com.rapid.framework.data.descriptor.IntRange;

import java.util.List;

public class ProjectSearchEngine implements SearchEngine {
    @Override
    public void search(String content, SearchPresentation presentation) {
        // 工程暂不支持空搜索内容
        if (StringUtils.isEmpty(content)) {
            return;
        }
        content = content.toLowerCase();
        ProjectFramework projectFramework = Platform.getProjectFramework();
        List<ProjectPreview> previews = projectFramework.getProjectPreviews();
        for (ProjectPreview preview : previews) {
            String projectName = preview.getName();
            String projectType = preview.getType();
            String lowerName = projectName.toLowerCase();
            String lowerType = projectType.toLowerCase();
            int contentIndexInName = lowerName.indexOf(content);
            int contentIndexInType = lowerType.indexOf(content);
            if (contentIndexInName >= 0 || contentIndexInType >= 0) {
                ProjectManager<?> manager =
                        projectFramework.getManager(preview.getTypeId());
                ProjectSearchableItem item = new ProjectSearchableItem(manager, preview);
                IntRange[] titleRanges = null;
                IntRange[] descRanges = null;
                if (contentIndexInName >= 0) {
                    titleRanges = new IntRange[] {
                            IntRange.forLength(contentIndexInName, content.length())
                    };
                }
                if (contentIndexInType >= 0) {
                    descRanges = new IntRange[] {
                            IntRange.forLength(contentIndexInType, content.length())
                    };
                }
                HighlightText title = new HighlightText(projectName, titleRanges);
                HighlightText description = new HighlightText(projectType, descRanges);
                item.setTitle(title);
                item.setDescription(description);
                presentation.addItem(item);
            }
        }
    }
}
