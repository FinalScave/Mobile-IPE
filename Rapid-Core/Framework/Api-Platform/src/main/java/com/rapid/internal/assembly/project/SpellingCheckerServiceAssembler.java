package com.rapid.internal.assembly.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.spelling.SpellingCheckerService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class SpellingCheckerServiceAssembler extends GlobalServiceAssembler<SpellingCheckerService> {
    @Override
    public Key<SpellingCheckerService> getKey() {
        return ProjectServiceKeys.SPELLING_CHECKER;
    }
}
