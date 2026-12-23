package studio.java.console.project.task.dex;

import com.rapid.toolchain.dalvik.dex.Dex;
import com.rapid.toolchain.dalvik.dx.cf.direct.DirectClassFile;
import com.rapid.toolchain.dalvik.dx.cf.direct.StdAttributeFactory;
import com.rapid.toolchain.dalvik.dx.command.dexer.DxContext;
import com.rapid.toolchain.dalvik.dx.dex.DexOptions;
import com.rapid.toolchain.dalvik.dx.dex.cf.CfOptions;
import com.rapid.toolchain.dalvik.dx.dex.cf.CfTranslator;
import com.rapid.toolchain.dalvik.dx.dex.file.DexFile;
import com.rapid.toolchain.dalvik.dx.merge.CollisionPolicy;
import com.rapid.toolchain.dalvik.dx.merge.DexMerger;
import com.rapid.api.project.task.BaseTask;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public abstract class DexTask extends BaseTask {

    public void dexFileToWrite(String classPath, File outputFile) throws IOException {
        Dex dex = classToDex(new FileInputStream(classPath), outputFile.getName());
        dex.writeTo(outputFile);
    }

    public Dex dexFile(File file) throws IOException {
        String name = file.getName();
        Dex dex = classToDex(new FileInputStream(file), name);
        return dex;
    }

    public Dex classToDex(InputStream stream, String entryName) throws IOException {
        CfOptions cf = new CfOptions();
        cf.positionInfo = 2;
        cf.localInfo = true;
        cf.strictNameCheck = true;
        cf.optimize = true;
        cf.optimizeListFile = null;
        cf.dontOptimizeListFile = null;
        DexOptions dexOptions = new DexOptions();
        dexOptions.minSdkVersion = 14;
        DexFile dexFile = new DexFile(dexOptions);
        byte[] bytes = new byte[1024];
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        while (true) {
            int read = stream.read(bytes);
            if (read == -1) {
                bytes = outputStream.toByteArray();
                outputStream.close();
                DirectClassFile directClassFile = new DirectClassFile(bytes, entryName, false);
                directClassFile.setAttributeFactory(StdAttributeFactory.THE_ONE);
                directClassFile.getMagic();
                dexFile.add(CfTranslator.translate(new DxContext(), directClassFile, bytes, cf, dexOptions, dexFile));
                outputStream.reset();
                dexFile.writeTo(outputStream, null, false);
                Dex dex = new Dex(outputStream.toByteArray());
                stream.close();
                outputStream.close();
                return dex;
            }
            outputStream.write(bytes, 0, read);
        }
    }

    public List<Dex> mergeDex(List<Dex> dexList) throws IOException {
        List<Dex> result = new ArrayList<>();
        List<Dex> tmpDexList = new ArrayList<>();
        int fieldCount = 0;
        int methodCount = 0;
        int protoIdCount = 0;
        int typeIdCount = 0;
        for (Dex dex : dexList) {
            fieldCount += dex.fieldIds().size();
            methodCount += dex.methodIds().size();
            protoIdCount += dex.protoIds().size();
            typeIdCount += dex.typeIds().size();
            if (fieldCount + methodCount + protoIdCount + typeIdCount < 62800) {
                tmpDexList.add(dex);
            } else {
                DexMerger merger = new DexMerger(tmpDexList.toArray(new Dex[0]),
                        CollisionPolicy.KEEP_FIRST, new DxContext());
                Dex mergedDex = merger.merge();
                if (mergedDex != null) {
                    result.add(mergedDex);
                }
                tmpDexList.clear();
                tmpDexList.add(dex);
                fieldCount = dex.fieldIds().size();
                methodCount = dex.methodIds().size();
                protoIdCount = dex.protoIds().size();
                typeIdCount = dex.typeIds().size();
            }
        }
        if (tmpDexList.size() != 0) {
            DexMerger merger = new DexMerger(tmpDexList.toArray(new Dex[0]),
                    CollisionPolicy.KEEP_FIRST, new DxContext());
            Dex mergedDex = merger.merge();
            if (mergedDex != null) {
                result.add(mergedDex);
            }
            tmpDexList.clear();
        }
        return result;
    }
}
