package com.rapid.toolchain.android.res;

import android.util.Log;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

/**
 * 直接解析R.txt文件生成R.class的工具类(跳过javac编译)
 */
public class RClassGenerator implements Opcodes {
    private static final String TAG = "RClassGenerator";

    public static class ResourceEntry {
        String type;   // id, string, layout, styleable
        String name;   // app_name
        Object value;  // Integer (对于 int) 或 List<Integer> (对于 int[])
        
        // 区分是 int 还是 int[]
        boolean isArray; 

        public ResourceEntry(String type, String name, Object value, boolean isArray) {
            this.type = type;
            this.name = name;
            this.value = value;
            this.isArray = isArray;
        }
    }

    /**
     * 解析aapt2生成的R.txt符号文件
     * @param rTxtFile R.txt文件
     */
    public static Map<String, List<ResourceEntry>> parseRTxt(File rTxtFile) throws IOException {
        // Map 结构: Key=资源类型(如 "id"), Value=该类型下的所有资源列表
        Map<String, List<ResourceEntry>> resources = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(rTxtFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                StringTokenizer tokenizer = new StringTokenizer(line, " ");
                if (tokenizer.countTokens() < 4) continue;

                String valTypeStr = tokenizer.nextToken(); // "int" or "int[]"
                String resType = tokenizer.nextToken();    // "id", "layout"...
                String resName = tokenizer.nextToken();    // "main_view"
                
                // 获取或者创建列表
                List<ResourceEntry> list = resources.computeIfAbsent(resType, k -> new ArrayList<>());

                if ("int".equals(valTypeStr)) {
                    // 解析 0x...
                    String valStr = tokenizer.nextToken();
                    list.add(new ResourceEntry(resType, resName, parseHex(valStr), false));
                } else if ("int[]".equals(valTypeStr)) {
                    // 解析 styleable 数组: { 0x..., 0x... }
                    // 此时 tokenizer 还没走完，后面的是数组内容
                    List<Integer> arrValues = new ArrayList<>();
                    while (tokenizer.hasMoreTokens()) {
                        String token = tokenizer.nextToken().replace("{", "").replace("}", "").replace(",", "").trim();
                        if (!token.isEmpty()) {
                            arrValues.add(parseHex(token));
                        }
                    }
                    list.add(new ResourceEntry(resType, resName, arrValues, true));
                }
            }
        }
        return resources;
    }

    private static Integer parseHex(String hex) {
        if (hex.startsWith("0x")) {
            // parseUnsignedInt 处理 0xFFFFFFFF 这种可能会溢出 signed int 的情况
            return Integer.parseUnsignedInt(hex.substring(2), 16);
        }
        return Integer.parseInt(hex);
    }

    /**
     * 为所有包名生成 R.class
     * @param targetPackageNames 需要生成R的包名列表（例如所有 AAR 的包名）
     * @param resources 解析好的资源表
     * @param outputRoot 输出根目录
     */
    public static void generateAll(Collection<String> targetPackageNames, Map<String, List<ResourceEntry>> resources, File outputRoot) {
        long startTime = System.currentTimeMillis();
        int count = 0;
        for (String pkg : targetPackageNames) {
            try {
                generateRForPackage(pkg, resources, outputRoot);
                count++;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        Log.i(TAG, "Generated " + count + " R.class sets in " + (System.currentTimeMillis() - startTime) + "ms");
    }

    public static void generateRForPackage(String pkg, Map<String, List<ResourceEntry>> resources, File rootDir) throws IOException {
        String pkgPath = pkg.replace('.', '/');
        
        // 生成 Outer Class: R.class
        generateOuterR(pkg, pkgPath, resources.keySet(), rootDir);

        // 生成 Inner Classes: R$id.class, R$string.class 等
        for (Map.Entry<String, List<ResourceEntry>> entry : resources.entrySet()) {
            generateInnerR(pkg, pkgPath, entry.getKey(), entry.getValue(), rootDir);
        }
    }

    /**
     * 生成外部类 R.class
     */
    private static void generateOuterR(String pkg, String pkgPath, Iterable<String> types, File rootDir) throws IOException {
        ClassWriter cw = new ClassWriter(0);
        
        // public final class R
        cw.visit(V1_8, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, pkgPath + "/R", null, "java/lang/Object", null);

        // 构造函数 <init>
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // 声明内部类链接
        for (String type : types) {
            cw.visitInnerClass(pkgPath + "/R$" + type, pkgPath + "/R", type, ACC_PUBLIC | ACC_STATIC | ACC_FINAL);
        }

        cw.visitEnd();
        writeClass(rootDir, pkgPath, "R", cw.toByteArray());
    }

    /**
     * 生成内部类 R$xxx.class
     */
    private static void generateInnerR(String pkg, String pkgPath, String type, List<ResourceEntry> items, File rootDir) throws IOException {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS); // 自动计算栈大小，styleable数组生成复杂需要自动计算

        String fullClassName = pkgPath + "/R$" + type;
        
        // public static final class R$id
        cw.visit(V1_8, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, fullClassName, null, "java/lang/Object", null);
        
        cw.visitInnerClass(fullClassName, pkgPath + "/R", type, ACC_PUBLIC | ACC_STATIC | ACC_FINAL);

        // <init>
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitMethodInsn(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();

        // 用于 <clinit> (styleable 数组初始化需要)
        MethodVisitor clinit = null;
        boolean hasArray = false;
        
        // 检查是否有数组，如果有，先创建 <clinit>
        for (ResourceEntry item : items) {
            if (item.isArray) {
                hasArray = true;
                break;
            }
        }
        
        if (hasArray) {
             clinit = cw.visitMethod(ACC_STATIC, "<clinit>", "()V", null, null);
             clinit.visitCode();
        }

        // 生成字段
        for (ResourceEntry item : items) {
            if (!item.isArray) {
                // public static final int name = value;
                // 如果要生成 non-final，去掉 ACC_FINAL，把 value 设为 null，并在 clinit 里 putstatic
                cw.visitField(ACC_PUBLIC | ACC_STATIC | ACC_FINAL, item.name, "I", null, item.value).visitEnd();
            } else {
                // int[] 数组: public static final int[] name;
                cw.visitField(ACC_PUBLIC | ACC_STATIC | ACC_FINAL, item.name, "[I", null, null).visitEnd();

                // 在 <clinit> 中初始化数组
                if (clinit != null && item.value instanceof List) {
                    List<Integer> vals = (List<Integer>) item.value;
                    
                    // 生成数组初始化的 Bytecode: int[] arr = new int[size];
                    generateIntPush(clinit, vals.size());
                    clinit.visitIntInsn(NEWARRAY, T_INT);
                    
                    for (int i = 0; i < vals.size(); i++) {
                        clinit.visitInsn(DUP); // 复制数组引用
                        generateIntPush(clinit, i); // 索引
                        generateIntPush(clinit, vals.get(i)); // 值
                        clinit.visitInsn(IASTORE); // store
                    }

                    // 赋值给 static 字段
                    clinit.visitFieldInsn(PUTSTATIC, fullClassName, item.name, "[I");
                }
            }
        }

        if (clinit != null) {
            clinit.visitInsn(RETURN);
            clinit.visitMaxs(0, 0); // 利用 COMPUTE_MAXS 自动算
            clinit.visitEnd();
        }

        cw.visitEnd();
        writeClass(rootDir, pkgPath, "R$" + type, cw.toByteArray());
    }

    private static void generateIntPush(MethodVisitor mv, int value) {
        if (value >= -1 && value <= 5) {
            mv.visitInsn(Opcodes.ICONST_0 + value);
        } else if (value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.BIPUSH, value);
        } else if (value >= Short.MIN_VALUE && value <= Short.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.SIPUSH, value);
        } else {
            mv.visitLdcInsn(value);
        }
    }

    private static void writeClass(File rootDir, String pkgPath, String className, byte[] data) throws IOException {
        File dir = new File(rootDir, pkgPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(new File(dir, className + ".class"))) {
            fos.write(data);
        }
    }
}
