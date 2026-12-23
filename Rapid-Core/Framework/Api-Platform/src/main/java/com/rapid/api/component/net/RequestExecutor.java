package com.rapid.api.component.net;

public interface RequestExecutor {

    Response execute(Request request);

    void executeAsync(Request request, OnRequestListener listener);

    interface OnRequestListener {
        void onResponse(Response response);

        void onFailure(Throwable e);
    }
}