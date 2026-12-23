package tdr.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.channels.FileChannel;

import dalvik.system.DexClassLoader;
import dalvik.system.PathClassLoader;

/**
 * 热加载器
 *
 * @author Scave
 */
public final class HotLoader {
    private static final String TAG = "Tiecode HotLoader";

    private static final String NAME_BASE_DEX_CLASS_LOADER = "dalvik.system.BaseDexClassLoader";
    private static final String FIELD_DEX_ELEMENTS = "dexElements";
    private static final String FIELD_PATH_LIST = "pathList";
    private static final String DEX_SUFFIX = ".dex";
    private static final String APK_SUFFIX = ".apk";
    private static final String JAR_SUFFIX = ".jar";
    private static final String OPTIMIZE_DEX_DIR = "odex";
    private static final String RES_APK_NAME = "res.ap_";
    private static final String LIB_DIR_NAME = "native_lib";

    /**
     * 在应用启动时进行热更新
     * 注意，本方法必须在Application onCreate之前调用
     * @param context 被调试软件的Application Context
     * @param patchDirPath 新构建的DEX、so库、res资源包、AndroidManifest.xml所处文件夹路径
     */
    public static void load(Context context, String patchDirPath) {
        if (context == null) {
            return;
        }
        //判断热更新文件存放目录是否可访问
        File patchDir = new File(patchDirPath);
        if (patchDir == null || !patchDir.exists()) {
            Log.e(TAG, "Hot load failed!");
            return;
        }
        try {
            updateNativeLib(context, patchDir);
            updateResources(context, patchDir);
            updateDex(context, patchDir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 更新so库
     */
    public static void updateNativeLib(Context context, File patchDir) {
        try {
            String libraryDirPath = context.getApplicationInfo().nativeLibraryDir;
            File newLibDir = new File(patchDir, LIB_DIR_NAME + File.separator + getSupportedABI());
            File[] libFiles = newLibDir.listFiles();
            if (libFiles == null) {
                return;
            }
            for (File libFile : libFiles) {
                copyFile(libFile, new File(libraryDirPath, libFile.getName()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void copyFile(File srcFile, File dstFile) throws IOException {
        if (!srcFile.exists() || !srcFile.isFile()) {
            return;
        }
        File parentDir = dstFile.getParentFile();
        if (parentDir == null) {
            return;
        }
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }
        if (!dstFile.exists()) {
            dstFile.createNewFile();
        }
        try (FileInputStream fileIns = new FileInputStream(srcFile); FileOutputStream fileOuts = new FileOutputStream(dstFile); FileChannel source = fileIns.getChannel(); FileChannel destination = fileOuts.getChannel()) {
            destination.transferFrom(source, 0, source.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取设备支持的ABI名称
     */
    private static String getSupportedABI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            String[] abis = Build.SUPPORTED_ABIS;
            for (String abi : abis) {
                if (abi.endsWith("64")) {
                    return abi;
                }
            }
            return abis[0];
        } else {
            return Build.CPU_ABI;
        }
    }

    /**
     * 更新资源
     */
    public static void updateResources(Context context, File patchDir) {
        try {
            AssetManager assetManager = context.getAssets();
            Method addAssetPath = assetManager.getClass().getMethod("addAssetPath", String.class);
            addAssetPath.invoke(assetManager, patchDir + File.separator + RES_APK_NAME);
            /*Resources superRes = context.getResources();
            Resources newRes = new Resources(assetManager, superRes.getDisplayMetrics(),
                    superRes.getConfiguration());
            Resources.Theme theme = newRes.newTheme();
            theme.setTo(context.getTheme());*/
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 更新DEX
     */
    private static void updateDex(Context context, File patchDir)
            throws NoSuchFieldException, ClassNotFoundException, IllegalAccessException {
        //File downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        File odexDir = context.getDir(OPTIMIZE_DEX_DIR, Context.MODE_PRIVATE);
        if (!odexDir.exists()) {
            odexDir.mkdir();
        }
        File[] files = patchDir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }
        String dexPath = getPatchDexPath(files);
        String odexPath = odexDir.getAbsolutePath();
        // 获取PathClassLoader
        PathClassLoader pathClassLoader = (PathClassLoader) context.getClassLoader();
        // 构建DexClassLoader，用于加载热更新dex
        DexClassLoader dexClassLoader = new DexClassLoader(dexPath, odexPath, null, pathClassLoader);
        // 获取PathClassLoader的Element数组
        Object pathElements = getDexElements(pathClassLoader);
        // 获取构建的DexClassLoader的Element数组
        Object dexElements = getDexElements(dexClassLoader);
        // 合并Element数组
        Object combineElementArray = combineElementArray(pathElements, dexElements);
        // 通过反射，将合并后的Element数组赋值给PathClassLoader中pathList里面的dexElements变量
        setDexElements(pathClassLoader, combineElementArray);
    }


    /**
     * 获取补丁dex文件路径集合
     * @return
     */
    private static String getPatchDexPath(File[] listFiles) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < listFiles.length; i++) {
            // 遍历查找文件中.dex .jar .apk .zip结尾的文件
            File file = listFiles[i];
            if (file.getName().endsWith(DEX_SUFFIX)
                    || file.getName().endsWith(APK_SUFFIX)
                    || file.getName().endsWith(JAR_SUFFIX)) {
                if (i != 0 && i != (listFiles.length - 1)) {
                    // 多个dex路径 添加默认的:分隔符
                    sb.append(File.pathSeparator);
                }
                sb.append(file.getAbsolutePath());
            }
        }
        return sb.toString();
    }

    /**
     * 合并Element数组，将补丁dex放在最前面
     *
     * @param pathElements PathClassLoader中pathList里面的Element数组
     * @param dexElements  补丁dex数组
     * @return 合并之后的Element数组
     */
    private static Object combineElementArray(Object pathElements, Object dexElements) {
        Class<?> componentType = pathElements.getClass().getComponentType();
        int i = Array.getLength(pathElements);// 原dex数组长度
        int j = Array.getLength(dexElements);// 热更新dex数组长度
        int k = i + j;// 总数组长度（原dex数组长度 + 补丁dex数组长度)
        Object result = Array.newInstance(componentType, k);// 创建一个类型为componentType，长度为k的新数组
        System.arraycopy(dexElements, 0, result, 0, j);// 补丁dex数组在前
        System.arraycopy(pathElements, 0, result, j, i);// 原dex数组在后
        return result;
    }

    /**
     * 获取Element数组
     * @param classLoader 类加载器
     */
    private static Object getDexElements(ClassLoader classLoader)
            throws ClassNotFoundException, NoSuchFieldException, IllegalAccessException {
        // 获取BaseDexClassLoader，是PathClassLoader以及DexClassLoader的父类
        Class<?> BaseDexClassLoaderClazz = Class.forName(NAME_BASE_DEX_CLASS_LOADER);
        // 获取pathList字段，并设置为可以访问
        Field pathListField = BaseDexClassLoaderClazz.getDeclaredField(FIELD_PATH_LIST);
        pathListField.setAccessible(true);
        // 获取DexPathList对象
        Object dexPathList = pathListField.get(classLoader);
        // 获取dexElements字段，并设置为可以访问
        Field dexElementsField = dexPathList.getClass().getDeclaredField(FIELD_DEX_ELEMENTS);
        dexElementsField.setAccessible(true);
        // 获取Element数组，并返回
        return dexElementsField.get(dexPathList);
    }

    /**
     * 通过反射，将合并后的Element数组赋值给PathClassLoader中pathList里面的dexElements变量
     * @param classLoader PathClassLoader类加载器
     * @param value       合并后的Element数组
     */
    private static void setDexElements(ClassLoader classLoader, Object value)
            throws ClassNotFoundException, NoSuchFieldException, IllegalAccessException {
        // 获取BaseDexClassLoader，是PathClassLoader以及DexClassLoader的父类
        Class<?> BaseDexClassLoaderClazz = Class.forName(NAME_BASE_DEX_CLASS_LOADER);
        // 获取pathList字段，并设置为可以访问
        Field pathListField = BaseDexClassLoaderClazz.getDeclaredField(FIELD_PATH_LIST);
        pathListField.setAccessible(true);
        // 获取DexPathList对象
        Object dexPathList = pathListField.get(classLoader);
        // 获取dexElements字段，并设置为可以访问
        Field dexElementsField = dexPathList.getClass().getDeclaredField(FIELD_DEX_ELEMENTS);
        dexElementsField.setAccessible(true);
        // 将合并后的Element数组赋值给dexElements变量
        dexElementsField.set(dexPathList, value);
    }
}
