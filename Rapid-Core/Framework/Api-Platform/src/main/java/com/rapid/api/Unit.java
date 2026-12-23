package com.rapid.api;

import com.rapid.api.framework.common.CommonFramework;
import com.rapid.api.framework.domain.DomainFramework;
import com.rapid.api.framework.program.ProgramFramework;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;

/**
 * 框架单元定义
 * @author Scave
 */
public enum Unit {
    /**
     * 全局单元
     */
    GLOBAL(Rapid.UNIQUE_ID, Rapid.UNIQUE_NAME),
    /**
     * 通用功能单元
     */
    COMMON(Ids.COMMON, "common"),
    /**
     * 项目单元
     */
    PROJECT(Ids.PROJECT, "project"),
    /**
     * 领域单元
     */
    DOMAIN(Ids.DOMAIN, "domain"),
    /**
     * 微程序单元
     */
    PROGRAM(Ids.PROGRAM, "program");

    public final int id;
    public final String name;

    Unit(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public interface Ids {
        int GLOBAL = Rapid.UNIQUE_ID;
        int COMMON = 1;
        int PROJECT = 2;
        int DOMAIN = 3;
        int PROGRAM = 4;
    }

    public interface Keys {
        public final static Key<CommonFramework> COMMON =
                new Key<>(CommonFramework.class, "COMMON_FRAMEWORK");
        public final static Key<ProjectFramework> PROJECT =
                new Key<>(ProjectFramework.class, "PROJECT_FRAMEWORK");
        public final static Key<DomainFramework> DOMAIN =
                new Key<>(DomainFramework.class, "DOMAIN_FRAMEWORK");
        public final static Key<ProgramFramework> PROGRAM =
                new Key<>(ProgramFramework.class, "PROGRAM_FRAMEWORK");
    }
}
