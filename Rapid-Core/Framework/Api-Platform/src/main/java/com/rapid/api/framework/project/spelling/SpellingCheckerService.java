package com.rapid.api.framework.project.spelling;

import com.rapid.internal.assembly.project.SpellingCheckerServiceAssembler;
import com.rapid.api.spelling.SpellingChecker;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

@AssembleBy(SpellingCheckerServiceAssembler.class)
public interface SpellingCheckerService extends Service, SpellingChecker {
}
