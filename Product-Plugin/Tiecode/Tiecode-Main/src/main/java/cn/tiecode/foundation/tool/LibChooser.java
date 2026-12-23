package cn.tiecode.foundation.tool;

import android.app.Activity;
import android.content.Context;

import com.qiplat.open.ui.widget.dialog.QiBottomCheckListDialog;
import com.qiplat.open.ui.widget.dialog.QiLoadingDialog;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import cn.tiecode.foundation.project.TieLibKeys;
import cn.tiecode.foundation.project.TieLibrary;
import cn.tiecode.foundation.project.TiecodeProject;

/**
 * 绳包选择管理器
 * @author Scave
 */
public class LibChooser {
    private final Context context;
    private final TiecodeProject project;

    public LibChooser(Context context, TiecodeProject project) {
        this.context = context;
        this.project = project;
    }

    public void chooseLibs(OnChooseListener listener) {
        File libInstallDir = project.getLibInstallDir();
        List<String> allLibs = scanAllLibs(libInstallDir);
        if (allLibs == null) {
            listener.onNoAnyLib();
            return;
        }
        List<String> usedLibs = scanUsedLibs();
        List<String> checkedLibs = new ArrayList<>(usedLibs);
        QiBottomCheckListDialog dialog = QiBottomCheckListDialog.make(context);
        dialog.setTitle("选择绳包");
        dialog.setItems(allLibs, (checked, index) -> {
            if (checked) {
                checkedLibs.add(allLibs.get(index));
            } else {
                checkedLibs.remove(allLibs.get(index));
            }
        });
        for (String usedLib : usedLibs) {
            int index = allLibs.indexOf(usedLib);
            if (index != -1) {
                dialog.setChecked(index, true);
            }
        }
        dialog.setPositiveButton("确定", v -> {
            QiLoadingDialog loadingDialog = QiLoadingDialog.make(context);
            loadingDialog.setTitle("导入绳包");
            loadingDialog.setTipText("正在将绳包链接到当前工程...");
            loadingDialog.setCancelable(false);
            new Thread() {
                @Override
                public void run() {
                    List<String> addedLibs = compareAdded(checkedLibs, usedLibs);
                    List<String> removedLibs = compareRemoved(checkedLibs, usedLibs);
                    copyLibs(addedLibs);
                    removeLibs(removedLibs);
                    ((Activity) context).runOnUiThread(() -> {
                        loadingDialog.dismiss();
                        listener.onSuccess();
                    });
                }
            }.start();
            dialog.dismiss();
        });
    }

    private List<String> compareAdded(List<String> checkedLibs, List<String> originLibs) {
        List<String> result = new ArrayList<>();
        for (String checkedLib : checkedLibs) {
            if (!originLibs.contains(checkedLib)) {
                result.add(checkedLib);
            }
        }
        return result;
    }

    private List<String> compareRemoved(List<String> checkedLibs, List<String> originLibs) {
        List<String> result = new ArrayList<>();
        for (String originLib : originLibs) {
            if (!checkedLibs.contains(originLib)) {
                result.add(originLib);
            }
        }
        return result;
    }

    private void removeLibs(List<String> libs) {
        for (String lib : libs) {
            File libDir = project.getChildFile(TieLibKeys.PROJECT_LIB_DIR + File.separator + lib);
            FileUtils.delete(libDir);
        }
    }

    private void copyLibs(List<String> checkedLibs) {
        File installDir = project.getLibInstallDir();
        for (String checkedLib : checkedLibs) {
            //如果绳包有依赖的绳包，则先copy依赖的绳包
            File installedLibDir = new File(installDir,  checkedLib);
            try {
                TieLibrary library = TieLibrary.readFromDir(installedLibDir);
                if (library.dependencies != null && library.dependencies.size() > 0) {
                    copyLibs(library.dependencies);
                }
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
            //如果已经拷贝到工程绳包下，则跳过拷贝
            File targetDir = project.getChildFile(TieLibKeys.PROJECT_LIB_DIR + File.separator + checkedLib);
            if (targetDir.exists()) {
                continue;
            }
            try {
                FileUtils.copyDir(installedLibDir, targetDir);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private List<String> scanAllLibs(File libStorageDir) {
        File[] files = libStorageDir.listFiles();
        if (files == null) {
            return null;
        }
        List<String> libs = new LinkedList<>();
        for (File file : files) {
            libs.add(file.getName());
        }
        return libs;
    }

    private List<String> scanUsedLibs() {
        List<String> libs = new LinkedList<>();
        File libDir = project.getChildFile(TieLibKeys.PROJECT_LIB_DIR);
        File[] files = libDir.listFiles();
        if (files != null) {
            for (File file : files) {
                libs.add(file.getName());
            }
        }
        return libs;
    }

    public interface OnChooseListener {
        void onNoAnyLib();
        void onSuccess();
    }
}
