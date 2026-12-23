package com.rapid.api.framework.project.spelling;

import com.rapid.api.spelling.DefaultSpellingChecker;

public class DefaultSpellingService extends DefaultSpellingChecker implements SpellingCheckerService {
    @Override
    public void dispose() {
        reset();
    }
}
