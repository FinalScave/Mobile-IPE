package com.rapid.util.security;

/**
 * 对禁止某些工具调用System.exit的控制
 *
 * @author Scave
 */
@SuppressWarnings("removal")
public final class SecurityMangerControl {
    private static SecurityManager defaultMgr;

    public static void disableSystemExit() {
        defaultMgr = System.getSecurityManager();
        ForbidExitSecurityManager securityManager = ForbidExitSecurityManager.getInstance();
        System.setSecurityManager(securityManager);
    }

    public static void enableSystemExit() {
        SecurityManager sysMgr = System.getSecurityManager();
        if (sysMgr instanceof ForbidExitSecurityManager) {
            System.setSecurityManager(defaultMgr);
        } else {
            System.setSecurityManager(null);
        }
    }
}
