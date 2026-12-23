# API 03：`Project` / `Language` / `Domain` / `VFS`

## 1. `Project API`

`Project API` 用于定义一种工程类型怎样被识别、创建、加载和管理。

### 1.1 核心对象

- `Project`
- `ProjectManager<T extends Project>`
- `CodeProjectManager<T extends Project>`
- `TypeDescription`
- `Template<T>`
- `ProjectFramework`

### 1.2 `ProjectManager` 关键职责

一个 `ProjectManager` 需要提供这些能力：

- `getIdentifier()`：工程类型 id
- `getTypeDescription()`：工程显示信息
- `newProject()`：创建工程对象
- `load(project, presentation)`：加载工程
- `isProjectDir(dir)`：识别工程目录
- `backup(project)`：备份工程
- `delete(project)`：删除工程
- `getTemplates()` / `addTemplate(...)`：工程模板能力
- `getFileManager()`：文件管理入口

### 1.3 最小示例

```java
package demo.plugin;

import com.rapid.api.project.CodeProjectManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.TypeDescription;

import java.io.File;

public class DemoProjectManager extends CodeProjectManager<DemoProject> {
    @Override
    public String getIdentifier() {
        return "demo.project";
    }

    @Override
    public TypeDescription getTypeDescription() {
        return new TypeDescription("示例工程", TypeDescription.APPLICATION, null);
    }

    @Override
    public DemoProject newProject() {
        return new DemoProject();
    }

    @Override
    public void load(DemoProject project, ProjectManager.LoadingPresentation presentation) {
        presentation.onSuccess();
    }

    @Override
    public boolean isProjectDir(File dir) {
        return new File(dir, "demo.json").exists();
    }
}
```

### 1.4 `ProjectFramework`

`ProjectFramework` 是工程体系的总入口。

常用能力：

- `getManagers()`
- `registerManager(...)`
- `getManager(typeId)`
- `getActiveManager()`
- `identifyProject(dir)`
- `getActiveProject()`
- `closeProject(project)`
- `getProjectCreationOptions()`

## 2. `Language API`

语言能力建议拆成“语言工厂 + 语言引擎”两层。

### 2.1 核心对象

- `LanguageFactory`
- `LanguageEngine`
- `DefaultLanguageEngine`
- `LanguageContext`
- completion / lint / hover / definition / rename provider
- `OperatorProvider`

### 2.2 `LanguageFactory`

负责把文件类型映射到语言对象。

关键方法：

- `getLanguageId()`：语言唯一 id
- `getAssociateFileType()`：关联文件后缀
- `newLanguage()`：创建语言对象

示例：

```java
package demo.plugin;

import com.rapid.api.lang.Language;
import com.rapid.api.lang.factory.LanguageFactory;

public class DemoLanguageFactory implements LanguageFactory {
    @Override
    public String getLanguageId() {
        return "demo.lang";
    }

    @Override
    public String getAssociateFileType() {
        return "demo";
    }

    @Override
    public Language newLanguage() {
        return new DemoLanguage();
    }
}
```

### 2.3 `LanguageEngine`

负责具体编辑能力。`LanguageEngine` 暴露的是一组 provider 槽位：

- `setCompletion(...)`
- `setLint(...)`
- `setHover(...)`
- `setDefinition(...)`
- `setReference(...)`
- `setRename(...)`
- `setSignatureHelp(...)`
- `setFormatting(...)`
- `setHighlight(...)`
- `setCodeAction(...)`
- `setCodeLens(...)`
- `setFolding(...)`
- `setElement(...)`

最常见的实现方式是继承 `DefaultLanguageEngine`：

```java
package demo.plugin;

import com.rapid.api.lang.engine.DefaultLanguageEngine;

public class DemoLanguageEngine extends DefaultLanguageEngine {
    public DemoLanguageEngine() {
        setCompletion(new DemoCompletionProvider());
        setLint(new DemoLintProvider());
        setHover(new DemoHoverProvider());
    }
}
```

### 2.4 `LanguageContext`

`LanguageContext` 用于承接项目和文档上下文，是语言引擎真正工作的环境对象。

对插件开发者来说，重点是理解：

- 引擎不是孤立运行的
- provider 往往依赖上下文中的项目、文档、虚拟文件信息

### 2.5 开发建议

- `LanguageFactory` 负责识别和创建
- `LanguageEngine` 负责编辑能力
- provider 最好按能力拆类，不要把所有逻辑塞进一个大类
- 语言能力通常应该使用 `scope` 限制到特定工程类型

## 3. `Domain API`

`Domain API` 用于扩展工作台、工具页、窗口和菜单。

### 3.1 核心对象

- `ToolPageFactory`
- `ToolPage`
- `WindowFactory`
- `Window`
- `DomainMenuAction`
- `TabMenuAction`
- 编辑器菜单动作相关接口

### 3.2 `ToolPageFactory` / `ToolPage`

`ToolPageFactory` 用于创建 ToolPage，签名是：

```java
ToolPage createToolPage(Project project, ProjectManager<?> projectManager)
```

`ToolPage` 需要实现的核心方法包括：

- `getPageId()`
- `getName()`
- `attachContext(Context context)`
- `createView(Context context, ViewGroup container)`
- `getAnchor()`
- `getMenus()`

最小示例：

```java
package demo.plugin;

import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.page.side.ToolPageFactory;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

public class DemoToolPageFactory implements ToolPageFactory {
    @Override
    public ToolPage createToolPage(Project project, ProjectManager<?> projectManager) {
        return new DemoToolPage();
    }
}
```

### 3.3 `WindowFactory` / `Window`

`WindowFactory` 的创建入口是：

```java
Window create(VirtualFile virtualFile)
```

`Window` 需要实现的核心方法包括：

- `getView()`
- `getName()`
- `getChannel()`
- `getVirtualFile()`
- `openVirtualFile(...)`
- `updateVirtualFile(...)`
- `onClose()`

开发建议：

- `channel` 用于区分不同打开方式
- `Window` 适合“文件视图”，不是全局工具页

## 4. `VFS API`

插件开发时，很多对象不是直接暴露本地 `File`，而是暴露 `VirtualFile`。

### 4.1 为什么要用 `VirtualFile`

因为宿主处理的文件来源不一定都是本地普通文件，例如：

- 本地文件
- Android Uri
- DocumentFile
- 压缩包内部文件
- 其它虚拟文件系统

### 4.2 `VirtualFile` 常用方法

- `getName()`
- `getExtension()`
- `getPath()`
- `isFile()` / `isDirectory()`
- `getParent()`
- `listChildren()`
- `findChild(name)`
- `openInputStream()` / `openOutputStream()`
- `asBytes()` / `asString()` / `asURI()`
- `rename(...)` / `delete()`

### 4.3 示例

```java
import com.rapid.framework.vfs.VirtualFile;

public void handleFile(VirtualFile file) {
    String name = file.getName();
    String ext = file.getExtension();
    String content = file.asString();
}
```

### 4.4 开发建议

- 只要 API 给的是 `VirtualFile`，就优先沿用 `VirtualFile`
- 不要急着把它强行转回本地 `File`
- 文件窗口、预览窗口、语言能力都应优先接受 `VirtualFile`

## 5. 组合开发建议

- 工程模型走 `ProjectManager`
- 代码智能走 `LanguageFactory + LanguageEngine`
- 工作台交互走 `ToolPage`、`Window`、菜单动作
- 文件对象优先使用 `VirtualFile`
