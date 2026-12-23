package com.rapid.util.android;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.rapid.util.IShizukuFileService;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;
import rikka.shizuku.shared.BuildConfig;

public class ShizukuUtils {

    private final Context context;
    private final ComponentName componentName;
    private final ServiceConnection serviceConnection;
    private IShizukuFileService fileService;
    private final Shizuku.UserServiceArgs userServiceArgs;

    public ShizukuUtils(Context context) {
        this.context = context;
        this.componentName = new ComponentName(context.getPackageName(), FileService.class.getName());
        this.serviceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                if (componentName.equals(name)) {
                    Log.e(TAG, "onServiceConnected: bind.............");
                    fileService = IShizukuFileService.Stub.asInterface(service);
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                if (componentName.equals(name)) {
                    unbindService();
                }
            }
        };
        this.userServiceArgs = new Shizuku.UserServiceArgs(this.componentName)
                .daemon(true)
                .debuggable(BuildConfig.DEBUG)
                .processNameSuffix("ipe_file_explorer_server")
                .version(1);
    }

    private static final String TAG = "IPE-Shizuku";
    private Shizuku.OnRequestPermissionResultListener requestPermissionResultListener = null;

    public Shizuku.OnRequestPermissionResultListener getRequestPermissionResultListener() {
        return requestPermissionResultListener;
    }

    public void setRequestPermissionResultListener(Shizuku.OnRequestPermissionResultListener requestPermissionResultListener) {
        try {
            Shizuku.addRequestPermissionResultListener(requestPermissionResultListener);
        }catch (Exception e) {
            Log.e(TAG, "setRequestPermissionResultListener", e);
        }
        this.requestPermissionResultListener = requestPermissionResultListener;
    }

    public boolean removeRequestPermissionResultListener() {
        try {
            if (requestPermissionResultListener != null) {
                Shizuku.removeRequestPermissionResultListener(requestPermissionResultListener);
                return true;
            }
            return false;
        }catch (Exception e) {
            return false;
        }
    }

    public boolean hasPermission() {
        try {
            return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED && !Shizuku.isPreV11();
        }catch (Exception e) {
            return false;
        }
    }

    public boolean requestPermission(int code) {
        try {
            Shizuku.requestPermission(code);
            return true;
        }catch (Exception e) {
            return false;
        }
    }

    public boolean bindService() {
        try {
            if (Shizuku.getVersion() < 10) {
                throw new Exception("requires Shizuku API 10.");
            }
            Shizuku.bindUserService(userServiceArgs, serviceConnection);
            return true;
        }catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean unbindService() {
        try {
            if (Shizuku.getVersion() < 10) {
                throw new RuntimeException("requires Shizuku API 10.");
            }
            Shizuku.unbindUserService(userServiceArgs, serviceConnection, true);
            return true;
        }catch (Exception e) {
            return false;
        }
    }

    public boolean peekService() {
        try {
            return Shizuku.getVersion() > 11 && (Shizuku.peekUserService(userServiceArgs, serviceConnection) != -1);
        }catch (Exception e) {
            return false;
        }
    }

    interface Shell {
        String exec(String cmd);
    }

    private static volatile Provider instance;

    public Provider getProvider() {
        if (instance == null) {
            synchronized (Provider.class) {
                if (instance == null) {
                    instance = new Provider(getFileService());
                }
            }
        }
        return instance;
    }

    private static final Handler handler = new Handler(Looper.getMainLooper());
    public void use(Runnable block) {
        if (Shizuku.pingBinder()) {
            if (!hasPermission()) {
                requestPermission(0);
                toast("请先授予Shizuku权限！");
            } else {
                block.run();
            }
        } else {
            toast("Shizuku服务未激活！");
        }
    }

    public void produce(Runnable block) {
        if (Shizuku.pingBinder()) {
            if (!hasPermission()) {
                requestPermission(0);
                toast("请先授予Shizuku权限！");
            } else {
                block.run();
            }
        } else {
            toast("Shizuku服务未激活！");
        }
    }

    private void toast(String msg) {
        handler.post(() -> {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        });
    }

    private IShizukuFileService getFileService() {
        if (!Shizuku.pingBinder()) throw new RuntimeException("Shizuku服务未激活！");
        if (this.fileService == null && !peekService()) {
            bindService();
//            throw new RuntimeException("Shizuku服务正在初始化，请等几分钟后再试一次");
        }
        return this.fileService;
    }

    static public class Provider implements Shell {
        private Provider(IShizukuFileService fileService) {
            this.fileService = fileService;
        }

        private final IShizukuFileService fileService;

        public IShizukuFileService getFileService() {
            return fileService;
        }

        private String readStream(InputStream inputStream) throws IOException {
            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line).append("\n");
                }
            }
            return builder.toString();
        }

        @Override
        public String exec(String cmd) {
            try {
                Class<Shizuku> shizukuClass = Shizuku.class;
                Method method = shizukuClass.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
                method.setAccessible(true);
                ShizukuRemoteProcess process = (ShizukuRemoteProcess) method.invoke(null, new String[] { "sh", "-c", cmd }, null, null);
                if (process == null) return "error";
                try {
                    return readStream(process.getInputStream());
                }catch (IOException e) {
                    return "error";
                }
            }catch (Exception e) {
                return "error";
            }
        }
    }

    static class FileService extends IShizukuFileService.Stub {

        @Override
        public boolean createNewFile(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            boolean created;
            try {
                created = file.createNewFile();
            }catch (IOException e) {
                created = false;
            }
            return created;
        }

        @Override
        public boolean canRead(String path) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.canRead();
        }

        @Override
        public boolean canWrite(String path) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.canWrite();
        }

        @Override
        public boolean delete(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.delete();
        }

        @Override
        public boolean exists(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.exists();
        }

        @Override
        public boolean isDirectory(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.isDirectory();
        }

        @Override
        public boolean isFile(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.isFile();
        }

        @Override
        public long lastModified(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return 0;
            File file = new File(path);
            return file.lastModified();
        }

        @Override
        public long length(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return 0;
            File file = new File(path);
            return file.length();
        }

        @Override
        public String[] list(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return null;
            File file = new File(path);
            return file.list();
        }

        @Override
        public boolean mkdirs(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.mkdirs();
        }

        @Override
        public boolean renameTo(String path, String dest) throws RemoteException {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.renameTo(new File(file.getParent(), dest));
        }

        @Override
        public ParcelFileDescriptor getParcelFileDescriptor(String path) throws RemoteException {
            if (TextUtils.isEmpty(path)) throw new RemoteException("getParcelFileDescriptor path is not be null");
            File file = new File(path);
            if (!file.exists()) throw new RemoteException("文件不存在：" + path);
            try {
                return ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_READ_WRITE
                );
            }catch (IOException e) {
                throw new RemoteException(e.getMessage());
            }
        }

        @Override
        public boolean setReadable(String path, boolean readable, boolean ownerOnly) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.setReadable(readable, ownerOnly);
        }

        @Override
        public boolean setWritable(String path, boolean writable, boolean ownerOnly) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.setWritable(writable, ownerOnly);
        }

        @Override
        public boolean setExecutable(String path, boolean executable, boolean ownerOnly) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.setExecutable(executable, ownerOnly);
        }

        @Override
        public boolean canExecute(String path) {
            if (TextUtils.isEmpty(path)) return false;
            File file = new File(path);
            return file.canExecute();
        }
    }
}
