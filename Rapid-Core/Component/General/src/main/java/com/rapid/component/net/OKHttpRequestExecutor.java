package com.rapid.component.net;

import androidx.annotation.NonNull;

import com.rapid.api.component.net.Body;
import com.rapid.api.component.net.Request;
import com.rapid.api.component.net.RequestExecutor;
import com.rapid.api.component.net.Response;
import com.rapid.api.component.net.ByteArrayResponse;
import com.rapid.util.Pair;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

public class OKHttpRequestExecutor implements RequestExecutor {

    @Override
    public Response execute(Request request) {
        Call call = newCall(request);
        byte[] bytes = new byte[0];
        int code = 200;
        try {
            okhttp3.Response response = call.execute();
            bytes = response.body().bytes();
            code = response.code();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ByteArrayResponse(code, bytes);
    }

    @Override
    public void executeAsync(Request request, OnRequestListener listener) {
        Call call = newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                listener.onFailure(e);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull okhttp3.Response response) throws IOException {
                byte[] bytes = response.body().bytes();
                listener.onResponse(new ByteArrayResponse(response.code(), bytes));
            }
        });
    }

    private Call newCall(Request request) {
        OkHttpClient client = new OkHttpClient();
        okhttp3.Request.Builder okhttpBuilder = new okhttp3.Request.Builder()
                .url(request.getRequestUrl())
                .headers(Headers.of(request.getHeaders().getHeaderMap()));
        Body body = request.getBody();
        switch (request.getMethod()) {
            case GET:
                okhttpBuilder.get();
                break;
            case POST: {
                RequestBody requestBody;
                Iterable<Pair<String, String>> pairs = body.asPairs();
                if (pairs != null) {
                    FormBody.Builder bodyBuilder = new FormBody.Builder();
                    for (Pair<String, String> pair : pairs) {
                        bodyBuilder.add(pair.key, pair.value);
                    }
                    requestBody = bodyBuilder.build();
                } else {
                    requestBody = RequestBody.create(body.getBytes());
                }
                okhttpBuilder.post(requestBody);
                break;
            }
            case PUT: {
                RequestBody requestBody;
                Iterable<Pair<String, String>> pairs = body.asPairs();
                if (pairs != null) {
                    FormBody.Builder bodyBuilder = new FormBody.Builder();
                    for (Pair<String, String> pair : pairs) {
                        bodyBuilder.add(pair.key, pair.value);
                    }
                    requestBody = bodyBuilder.build();
                } else {
                    requestBody = RequestBody.create(body.getBytes());
                }
                okhttpBuilder.put(requestBody);
                break;
            }
            case DELETE: {
                if (body == null) {
                    okhttpBuilder.delete();
                    break;
                }
                RequestBody requestBody;
                Iterable<Pair<String, String>> pairs = body.asPairs();
                if (pairs != null) {
                    FormBody.Builder bodyBuilder = new FormBody.Builder();
                    for (Pair<String, String> pair : pairs) {
                        bodyBuilder.add(pair.key, pair.value);
                    }
                    requestBody = bodyBuilder.build();
                } else {
                    requestBody = RequestBody.create(body.getBytes());
                }
                okhttpBuilder.delete(requestBody);
                break;
            }
        }
        okhttp3.Request okhttpRequest = okhttpBuilder.build();
        Call call = client.newCall(okhttpRequest);
        return call;
    }
}
