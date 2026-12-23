package com.rapid.api.framework.program.builtin;

import android.net.Uri;

import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.annotation.PathSuffix;
import com.rapid.framework.program.ProgramInstaller;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.program.ProgramServiceAssembler;

/**
 * 微程序功能提供器
 * @author Scave
 */
@AssembleBy(ProgramServiceAssembler.class)
public interface ProgramService extends Service {

    /**
     * 加载嵌入的微程序组件
     */
    void loadBuiltinProgram();

    /**
     * 加载内置的微程序组件
     */
    void loadInternalProgram();

    /**
     * 加载第三方微程序组件
     */
    void loadThirdPartyPrograms();

    /**
     * 激活所有微程序组件
     */
    void activateAllPrograms();

    /**
     * 安装微程序
     * @param path 微程序路径
     */
    void installProgram(@PathSuffix(FileSuffixes.PROGRAM_PACKAGE) String path,
                       ProgramInstaller.InstallProgramCallback callback);

    /**
     * 安装微程序
     * @param uri 微程序Uri
     */
    void installProgram(Uri uri, ProgramInstaller.InstallProgramCallback callback);

    /**
     * 打开微程序
     * @param id 微程序ID
     * @param uri URI
     */
    void openProgram(String id, Uri uri);
}
