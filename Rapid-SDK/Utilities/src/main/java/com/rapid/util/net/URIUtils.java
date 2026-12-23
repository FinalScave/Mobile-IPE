package com.rapid.util.net;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

/**
 * URI工具类
 * @author Scave
 */
public final class URIUtils {
    /**
     * Get the suffix of a uri
     * @param uri target uri
     * @return the suffix of a uri contains dot symbol
     */
    public static String getURISuffix(URI uri) {
        String fragment = uri.getFragment();
        if (fragment == null) {
            String path = uri.getPath();
            if (path == null || path.isEmpty()) {
                String authority = uri.getAuthority();
                if (authority != null) {
                    String s = subAfterChar(authority, '.');
                    if (s != null) {
                        return s;
                    }
                } else {
                    String part = uri.getSchemeSpecificPart();
                    String s = subAfterChar(part, '.');
                    if (s != null) {
                        return s;
                    }
                }
            } else {
                String s = subAfterChar(path, '.');
                if (s != null) {
                    return s;
                }
            }
        } else {
            String s = subAfterChar(fragment, '.');
            if (s != null) {
                return s;
            }
        }
        return "";
    }

    /**
     * Get the name of specific uri
     * @param uri target uri
     */
    public static String getURIName(URI uri) {
        String fragment = uri.getFragment();
        if (fragment == null) {
            String path = uri.getPath();
            if (path == null || path.isEmpty()) {
                String authority = uri.getAuthority();
                if (authority != null) {
                    String s = subAfterChar(authority, '/');
                    if (s != null) {
                        return s;
                    }
                } else {
                    String part = uri.getSchemeSpecificPart();
                    String s = subAfterChar(part, '/');
                    if (s != null) {
                        return s;
                    }
                }
            } else {
                String s = subAfterChar(path, '/');
                if (s != null) {
                    return s;
                }
            }
        } else {
            String s = subAfterChar(fragment, '/');
            if (s != null) {
                return s;
            }
        }
        return fragment;
    }

    private static String subAfterChar(String text, char ch) {
        int index = text.lastIndexOf(ch);
        if (index != -1) {
            return text.substring(index + 1);
        }
        return null;
    }

    /**
     * 解析URI query表
     * @param uri 欲解析的URI
     * @return Map
     */
    public static Map<String, String> parseQueryMap(URI uri) {
        String query = uri.getQuery();
        if (query == null) {
            return null;
        }
        Map<String, String> map = new HashMap<>();
        int pos;
        if (query.indexOf('&') != -1) {
            String[] queries = query.split("&");
            for (String s : queries) {
                pos = s.indexOf('=');
                String key = s.substring(0, pos);
                String value = s.substring(pos + 1);
                map.put(key, value);
            }
        } else if ((pos = query.indexOf('=')) != -1){
            String key = query.substring(0, pos);
            String value = query.substring(pos + 1);
            map.put(key, value);
        }
        return map;
    }

    /**
     * 获取指定键对应的query内容
     * @param key 键名
     * @return query值
     */
    public static String getQueryValue(URI uri, String key) {
        String query = uri.getQuery();
        if (query == null) {
            return null;
        }
        int pos;
        if (query.indexOf('&') != -1) {
            String[] queries = query.split("&");
            for (String s : queries) {
                pos = s.indexOf('=');
                String tmp = s.substring(0, pos);
                if (key.equals(tmp)) {
                    return s.substring(pos + 1);
                }
            }
        } else if ((pos = query.indexOf('=')) != -1){
            String tmp = query.substring(0, pos);
            if (key.equals(tmp)) {
                return query.substring(pos + 1);
            }
        }
        return null;
    }

    public static URI changeSchema(URI uri, String schema) {
        if (uri.getScheme().equals(schema)) {
            return uri;
        }
        String path = uri.getPath();
        String query = uri.getQuery();
        String fragment = uri.getFragment();
        try {
            return new URI(schema, null, path, query, fragment);
        } catch (URISyntaxException e) {
            return uri;
        }
    }

    public static boolean isFile(URI uri) {
        return isSpecifiedSchema(uri, "file");
    }

    public static boolean isSpecifiedSchema(URI uri, String schema) {
        if (uri.getScheme().equals(schema)) {
            return true;
        }
        return false;
    }

    public static File toFile(URI uri) {
        return new File(uri.getPath());
    }
}
