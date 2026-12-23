package com.qiplat.develop.framework.project;

import com.qiplat.develop.framework.project.OpenedProjectBean;
import java.util.List;

/**
* 多工程跨进程服务
*/
interface IMultiProjectService {

   /**
   * 注册一个已打开的工程
   */
   void registerOpenedProject(in OpenedProjectBean bean);

   /**
   * 移除一个已打开的工程
   */
   void removeOpenedProject(in OpenedProjectBean bean);

   /**
   * 获取所有已打开的工程
   */
   List<OpenedProjectBean> getOpenedProjects();
}
