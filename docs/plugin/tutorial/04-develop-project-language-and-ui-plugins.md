# 教程 04：开发 Project / Language / UI 插件

## 1. 开发 Project 插件

Project 插件负责定义一种工程类型如何被识别、创建、加载和管理。

适合场景：

- 新工程类型
- 工程模板
- 项目导入与识别
- 文件树规则
- 文件创建、文件打开、文件展开规则
- 工具链接入

### 1.1 `ProjectManager` 的职责

一个 `ProjectManager` 通常要回答这些问题：

- 工程类型 id 是什么
- 工程显示名称是什么
- 怎么创建新的工程对象
- 怎么判断一个目录是不是该工程类型
- 怎么加载工程
- 怎么备份、删除工程

### 1.2 最小 `ProjectManager` 示例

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

### 1.3 注册方式

```json
{
  "point": "project.manager",
  "class": "demo.plugin.DemoProjectManager"
}
```

### 1.4 开发建议

- `getIdentifier()` 保持稳定，后续很多 `scope` 会依赖它
- `isProjectDir()` 要尽量快速、稳定
- `load()` 中用 `presentation.onFailure(e)` 反馈失败，而不是静默吞掉
- 模板、新建选项、文件规则可以拆成独立 point，不要都塞进 `ProjectManager`

## 2. 开发 Language 插件

Language 插件负责“文件是什么语言”以及“语言有什么编辑能力”。

通常拆成两层：

1. `LanguageFactory`：文件类型与语言对象关联
2. `LanguageEngine`：补全、诊断、悬停、跳转等编辑能力

### 2.1 `LanguageFactory` 示例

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

### 2.2 `LanguageEngine` 示例

```java
package demo.plugin;

import com.rapid.api.lang.engine.DefaultLanguageEngine;

public class DemoLanguageEngine extends DefaultLanguageEngine {
    public DemoLanguageEngine() {
        setCompletion(new DemoCompletionProvider());
        setLint(new DemoLintProvider());
        setHover(new DemoHoverProvider());
        setDefinition(new DemoDefinitionProvider());
    }
}
```

### 2.3 注册方式

注册语言工厂：

```json
{
  "point": "project.language",
  "class": "demo.plugin.DemoLanguageFactory",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

注册语言引擎：

```json
{
  "point": "project.language.engine",
  "class": "demo.plugin.DemoLanguageEngine",
  "language": "demo.lang",
  "scope": {
    "unit": "project",
    "identifier": "demo.project"
  }
}
```

### 2.4 语言插件开发建议

- `getLanguageId()` 和 `project.language.engine` 里的 `language` 要保持一致
- `getAssociateFileType()` 只写后缀，不写点号
- 语言能力通常跟工程类型绑定，建议使用 `scope`
- 先从 `completion`、`lint`、`hover` 这类高频能力开始做

## 3. 开发 ToolPage 插件

ToolPage 适合做侧边工具页、底部工具页、项目辅助页。

### 3.1 `ToolPageFactory` 示例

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

### 3.2 `ToolPage` 最小实现示例

```java
package demo.plugin;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.rapid.api.component.page.side.PageAnchor;
import com.rapid.api.component.page.side.ToolPage;
import com.rapid.api.component.page.side.ToolPageMenuRegistry;

public class DemoToolPage implements ToolPage {
    @Override
    public String getPageId() {
        return "demo.tool.page";
    }

    @Override
    public String getName() {
        return "Demo Tool";
    }

    @Override
    public void attachContext(Context context) {
    }

    @Override
    public View createView(Context context, ViewGroup container) {
        return new TextView(context);
    }

    @Override
    public PageAnchor getAnchor() {
        return PageAnchor.LEFT;
    }

    @Override
    public ToolPageMenuRegistry getMenus() {
        return null;
    }
}
```

### 3.3 注册方式

```json
{
  "point": "domain.toolPageFactory",
  "class": "demo.plugin.DemoToolPageFactory"
}
```

## 4. 开发 Window 插件

Window 适合做文件预览、特殊编辑器、可重复打开的窗口能力。

### 4.1 `WindowFactory` 示例

```java
package demo.plugin;

import com.rapid.api.component.widget.window.Window;
import com.rapid.api.component.widget.window.WindowFactory;
import com.rapid.framework.vfs.VirtualFile;

public class DemoWindowFactory implements WindowFactory {
    @Override
    public Window create(VirtualFile virtualFile) {
        return new DemoWindow(virtualFile);
    }
}
```

### 4.2 `Window` 最小实现示例

```java
package demo.plugin;

import android.view.View;
import android.widget.TextView;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Window;
import com.rapid.framework.vfs.VirtualFile;

public class DemoWindow implements Window {
    private final VirtualFile virtualFile;
    private final View view;

    public DemoWindow(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        this.view = new TextView(Platform.getApplicationContext());
    }

    @Override
    public View getView() {
        return view;
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public String getChannel() {
        return "demo-preview";
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
    }

    @Override
    public void onClose() {
    }
}
```

### 4.3 注册方式

```json
{
  "point": "domain.windowFactory",
  "class": "demo.plugin.DemoWindowFactory",
  "channel": "demo-preview"
}
```

开发建议：

- `channel` 用于区分窗口打开通道，要保持稳定
- `Window.getChannel()` 和 point 里的 `channel` 应保持一致
- `Window` 适合处理文件视图，不适合承担全局初始化逻辑

## 5. 开发菜单插件

### 5.1 工作台菜单

```json
{
  "point": "domain.menu",
  "class": "demo.plugin.DemoDomainMenuAction"
}
```

### 5.2 工作台编辑菜单

```json
{
  "point": "domain.menu.edit",
  "class": "demo.plugin.DemoEditMenuAction"
}
```

### 5.3 文件菜单

```json
{
  "point": "project.menu.file",
  "class": "demo.plugin.DemoFileMenuAction"
}
```

### 5.4 编辑器菜单

```json
{
  "point": "domain.menu.editor.code",
  "class": "demo.plugin.DemoCodeMenuAction"
}
```

## 6. 常见组合方案

### 6.1 新工程 + 语言支持

常见 point：

- `project.manager`
- `project.template`
- `project.creationOption`
- `project.language`
- `project.language.engine`

### 6.2 ToolPage + Window

适合：

- 左侧工具页展示列表
- 双击某项后用自定义 Window 打开内容

常见 point：

- `domain.toolPageFactory`
- `domain.windowFactory`
- `domain.menu.windowTab`

### 6.3 工程文件规则扩展

适合：

- 为特定文件类型提供创建、打开、展开能力

常见 point：

- `project.file.creationOption`
- `project.file.openingOption`
- `project.file.expansionCase`
- `project.file.openWithEditor`

## 7. 常见错误

- `project.manager`、`project.language`、`project.language.engine` 的 id 不一致
- ToolPage 的公开包名写错
- Window 的 `channel` 声明和实现不一致
- 把项目相关菜单误注册到全局 point
- 语言能力未加 `scope`，导致错误工程也生效
