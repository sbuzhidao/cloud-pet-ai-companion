package com.yunpet.pet;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MaterialStore {
    public static final String[] CATEGORIES = {"头饰", "裙子", "鞋子", "配饰"};
    private static final String PREFS = "dressup_materials";
    private static final String KEY = "items";

    public static class Item {
        public String id;
        public String category;
        public String path;
        public String cardPath;
        public String name;
        public String remoteId;
        public String addedBy;
        public boolean failed;
    }

    public static File dir(Context context) {
        File dir = new File(context.getFilesDir(), "dressup_materials");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static List<Item> list(Context context) {
        List<Item> result = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Item item = new Item();
                item.id = obj.optString("id");
                item.category = obj.optString("category");
                item.path = obj.optString("path");
                item.cardPath = obj.optString("cardPath");
                item.name = obj.optString("name");
                item.remoteId = obj.optString("remoteId");
                item.addedBy = obj.optString("addedBy");
                item.failed = obj.optBoolean("failed", false);
                if (new File(item.path).exists()) result.add(item);
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    public static List<Item> byCategory(Context context, String category) {
        List<Item> result = new ArrayList<>();
        for (Item item : list(context)) {
            if (category.equals(item.category)) result.add(item);
        }
        return result;
    }

    public static Item add(Context context, Uri uri, String category, String fileName) {
        return add(context, uri, category, fileName, "", "");
    }

    public static Item add(Context context, Uri uri, String category, String fileName,
                           String remoteId, String addedBy) {
        try {
            InputStream in = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (in != null) in.close();
            if (bitmap == null) return null;

            int max = 1200;
            if (bitmap.getWidth() > max || bitmap.getHeight() > max) {
                float ratio = Math.min((float) max / bitmap.getWidth(), (float) max / bitmap.getHeight());
                bitmap = Bitmap.createScaledBitmap(bitmap,
                        Math.round(bitmap.getWidth() * ratio),
                        Math.round(bitmap.getHeight() * ratio), true);
            }

            String id = "m_" + System.currentTimeMillis();
            File file = new File(dir(context), id + ".jpg");
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }

            Item item = new Item();
            item.id = id;
            item.category = category;
            item.path = file.getAbsolutePath();
            item.cardPath = "";
            item.name = fileName;
            item.remoteId = remoteId == null ? "" : remoteId;
            item.addedBy = addedBy == null ? "" : addedBy;
            item.failed = false;

            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("id", item.id);
            obj.put("category", item.category);
            obj.put("path", item.path);
            obj.put("cardPath", item.cardPath);
            obj.put("name", item.name);
            obj.put("remoteId", item.remoteId);
            obj.put("addedBy", item.addedBy);
            obj.put("failed", item.failed);
            array.put(obj);
            prefs.edit().putString(KEY, array.toString()).apply();
            return item;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void rename(Context context, String id, String name) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (id.equals(obj.optString("id"))) {
                    obj.put("name", name == null ? "" : name.substring(0, Math.min(40, name.length())));
                    break;
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static boolean deleteByRemote(Context context, String remoteId) {
        if (remoteId == null || remoteId.isEmpty()) return false;
        boolean removed = false;
        for (Item item : list(context)) {
            if (remoteId.equals(item.remoteId)) {
                delete(context, item);
                removed = true;
            }
        }
        return removed;
    }

    public static void updateRemoteName(Context context, String remoteId, String name) {
        if (remoteId == null || remoteId.isEmpty() || name == null || name.isEmpty()) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (remoteId.equals(obj.optString("remoteId"))) {
                    obj.put("name", name.substring(0, Math.min(40, name.length())));
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static boolean hasRemote(Context context, String remoteId) {
        if (remoteId == null || remoteId.isEmpty()) return false;
        for (Item item : list(context)) if (remoteId.equals(item.remoteId)) return true;
        return false;
    }

    public static void attachCard(Context context, String id, java.io.File cardFile) {
        update(context, id, cardFile.getAbsolutePath(), false);
    }

    public static void markFailed(Context context, String id) {
        update(context, id, null, true);
    }

    private static void update(Context context, String id, String cardPath, boolean failed) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (id.equals(obj.optString("id"))) {
                    if (cardPath != null) obj.put("cardPath", cardPath);
                    obj.put("failed", failed);
                    break;
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static void delete(Context context, Item item) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            JSONArray next = new JSONArray();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (!item.id.equals(obj.optString("id"))) next.put(obj);
            }
            prefs.edit().putString(KEY, next.toString()).apply();
            if (item.path != null) new File(item.path).delete();
            if (item.cardPath != null && !item.cardPath.isEmpty()) new File(item.cardPath).delete();
        } catch (Exception ignored) {
        }
    }

    public static int categoryIndex(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) return i;
        }
        return 0;
    }
}
