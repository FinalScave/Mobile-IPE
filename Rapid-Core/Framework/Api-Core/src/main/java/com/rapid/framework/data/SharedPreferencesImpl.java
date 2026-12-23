package com.rapid.framework.data;

import com.rapid.util.file.FileUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

public class SharedPreferencesImpl implements SharedPreferences {
    private File settingFile;
    private JSONObject rootObject;

    public SharedPreferencesImpl(String filepath) {
        this(new File(filepath));
    }

    public SharedPreferencesImpl(File settingFile) {
        this.settingFile = settingFile;
        if (settingFile.exists()) {
            try {
                rootObject = new JSONObject(FileUtils.readFile(settingFile));
            } catch (JSONException | IOException e) {
                e.printStackTrace();
            }
        } else {
            File parentFile = settingFile.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            rootObject = new JSONObject();
        }
    }

    @Override
    public JSONObject getJSONObject(String key) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getJSONObject(key) : null;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public boolean putJSONObject(String key, JSONObject value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public JSONArray getJSONArray(String key) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getJSONArray(key) : null;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public boolean putJSONArray(String key, JSONArray value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public String getString(String key) {
        return getString(key, null);
    }

    @Override
    public String getString(String key, String defaultValue) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getString(key) : defaultValue;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return defaultValue;
    }

    @Override
    public boolean putString(String key, String value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public boolean getBoolean(String key, boolean defaultValue) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getBoolean(key) : defaultValue;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return defaultValue;
    }

    @Override
    public boolean putBoolean(String key, boolean value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public int getInt(String key, int defaultValue) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getInt(key) : defaultValue;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return defaultValue;
    }

    @Override
    public boolean putInt(String key, int value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public double getDouble(String key, double defaultValue) {
        if (rootObject != null) {
            try {
                return rootObject.has(key) ? rootObject.getDouble(key) : defaultValue;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return defaultValue;
    }

    @Override
    public boolean putDouble(String key, double value) {
        if (rootObject != null) {
            try {
                rootObject.put(key, value);
                return true;
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public boolean remove(String key) {
        if (rootObject != null) {
            rootObject.remove(key);
            return true;
        }
        return false;
    }

    @Override
    public boolean commit() {
        if (rootObject != null) {
            try {
                if (!settingFile.exists()) {
                    if (!settingFile.createNewFile()) {
                        return false;
                    }
                }
                FileUtils.writeFile(rootObject.toString(3), settingFile);
                return true;
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
