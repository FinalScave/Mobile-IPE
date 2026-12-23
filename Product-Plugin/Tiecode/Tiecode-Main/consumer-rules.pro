-keep class cn.tiecode.android.util.LinkTool {
    public *;
}

# 插件注册组件
-keep class com.tiecode.TiecodePluginApplication {public *;}
-keep class com.tiecode.setting.** {public *;}

-keep class cn.tiecode.android.project.TiecodeAppProjectManager {public *;}
-keep class cn.tiecode.android.event.* {public *;}
-keep class cn.tiecode.android.menu.** { *; }
-keep class cn.tiecode.android.page.** {public *; }

-keep class cn.tiecode.html.project.TieWebPageProjectManager {public *;}

-keep class cn.tiecode.foundation.event.* {public *;}
-keep class cn.tiecode.foundation.menu.** { *; }
-keep class cn.tiecode.api.** {public *;}

-keep class cn.tiecode.foundation.project.option.* {public *;}
-keep class cn.tiecode.foundation.project.component.* {public *;}
-keep class cn.tiecode.foundation.extension.point.* {public *;}
-keep class cn.tiecode.android.extension.point.* {public *;}
-keep class cn.tiecode.foundation.lang.tie.color.** {public *;}
