# kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }

# 平台
-keep @com.rapid.framework.annotation.KeepConstructor class * { public <init>(*); }
-keep @com.rapid.framework.annotation.KeepAll class * { public *; }
-keepclassmembers class * { @com.rapid.framework.annotation.Keep *; }
-keep class com.qiplat.develop.App { public *;}
-keep class com.qiplat.develop.framework.common.crash.CrashHandler { public *; }
-keepclasseswithmembernames class com.qiplat.develop.page.module.sponsor.Sponsor { native <methods>; }
-keep class com.qiplat.develop.framework.project.component.ProjectStructureState { *; }
-keep class com.qiplat.develop.framework.common.command.MethodCommandsRegistry { public *; }
-keep public class com.qiplat.develop.R$* { *; }

# 第三方库
# androidx
-keep class androidx.**{*;}
-keep class com.google.android.material.**{*;}
-keep class android.support.**{*;}
-keep class * implements androidx.viewbinding.ViewBinding {*;}
# Gson
-keep class com.google.gson.** {*;}
# QuickAdapter
-keep class com.chad.library.adapter.** {*;}
# just agenweb
-keep class com.just.agentweb.** {*;}
# 权限申请
-keep class com.permissionx.guolindev** {*;}
# X5
-dontwarn dalvik.**
-dontwarn com.tencent.smtt.**
-keep class com.tencent.smtt.** {
    *;
}
-keep class com.tencent.tbs.** {
    *;
}
# Bugly
-keep public class com.tencent.bugly.**{*;}
# Bmob
-keep class cn.bmob.v3.** {*;}
-keep class * extends cn.bmob.v3.BmobObject {
    *;
}
-keep class org.repackage.** {*;}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keep class com.uc.** { *; }

### 基础配置
-keep public class * implements java.io.Serializable {*;}

-keepclassmembers class * {
   public <init> (org.json.JSONObject);
}

-keep class rikka.shizuku.** { *; }
-dontwarn rikka.shizuku.**

-dontnote ** #不提示
-dontwarn ** #不警告
