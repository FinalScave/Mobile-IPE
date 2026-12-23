# 由于R8+kotlin存在bug，在特定情景下擦除泛型signature，会引起自身的逻辑处理错误，此处需手动保持泛型不混淆
-keep class com.qiplat.cloud.service.CloudServiceRuntime {
   public *;
}