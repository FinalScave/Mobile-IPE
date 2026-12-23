package com.rapid.api.component.net;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public interface Request {
    Method getMethod();

    String getRequestUrl();

    Headers getHeaders();

    Body getBody();

    class Builder {
        private Method method;
        private StringMapHeaders headers = new StringMapHeaders();
        private String url;
        private Body body;

        public Builder method(Method method) {
            this.method = method;
            return this;
        }

        public Builder header(String key, String value) {
            headers.put(key, value);
            return this;
        }

        public Builder header(String confExpr) {
            int i = confExpr.indexOf('=');
            if (i == -1) {
                throw new IllegalArgumentException("confExpr is not contains '='");
            }
            String key = confExpr.substring(0, i).trim();
            String value = confExpr.substring(i + 1).trim();
            header(key, value);
            return this;
        }

        public Builder headers(Map<String, String> map) {
            headers.putAll(map);
            return this;
        }

        public Builder headers(JSONObject headers) {
            Iterator<String> keys = headers.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                try {
                    header(key, headers.getString(key));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder body(Body body) {
            this.body = body;
            return this;
        }

        public Request build() {
            return new InternalRequest(this);
        }

        private static class InternalRequest implements Request {
            private Builder builder;

            private InternalRequest(Builder builder) {
                this.builder = builder;
            }

            @Override
            public Method getMethod() {
                return builder.method;
            }

            @Override
            public String getRequestUrl() {
                return builder.url;
            }

            @Override
            public Headers getHeaders() {
                return builder.headers;
            }

            @Override
            public Body getBody() {
                return builder.body;
            }
        }
    }
}