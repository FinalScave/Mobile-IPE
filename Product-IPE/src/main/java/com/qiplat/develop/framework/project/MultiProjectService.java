package com.qiplat.develop.framework.project;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
/*
public class MultiProjectService extends Service {
    private final IMultiProjectService.Stub binder = new IMultiProjectService.Stub() {
        private List<OpenedProjectBean> openedProjects = new ArrayList<>();

        @Override
        public void registerOpenedProject(OpenedProjectBean bean) throws RemoteException {
            openedProjects.add(bean);
        }

        @Override
        public void removeOpenedProject(OpenedProjectBean bean) throws RemoteException {
            Iterator<OpenedProjectBean> iterator = openedProjects.iterator();
            while (iterator.hasNext()) {
                OpenedProjectBean next = iterator.next();
                if (next.name.equals(bean.name)
                        && next.path.equals(bean.path)
                        && next.klass.equals(bean.klass)) {
                    iterator.remove();
                    break;
                }
            }
        }

        @Override
        public List<OpenedProjectBean> getOpenedProjects() throws RemoteException {
            return openedProjects;
        }
    };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }
}
*/