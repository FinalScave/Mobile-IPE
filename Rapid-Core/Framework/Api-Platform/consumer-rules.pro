-keep class com.rapid.api.** { public *; protected *; }
-keepclassmembers class com.rapid.internal.** {
    public <methods>;
    protected <methods>;
    <init>(**);
}