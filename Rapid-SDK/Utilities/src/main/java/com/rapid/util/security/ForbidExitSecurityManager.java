package com.rapid.util.security;

/**
 * 禁止某些工具调用System.exit
 * @author Scvae
 */
@SuppressWarnings("removal")
public final class ForbidExitSecurityManager extends SecurityManager {
    private static ForbidExitSecurityManager INSTANCE;

    private ForbidExitSecurityManager() {}

    public static ForbidExitSecurityManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ForbidExitSecurityManager();
        }
        return INSTANCE;
    }

    @Override
    public void checkExit(int status) {
        throw new RuntimeException("Forbid exit!");
    }
}
