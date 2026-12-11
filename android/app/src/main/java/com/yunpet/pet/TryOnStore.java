package com.yunpet.pet;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class TryOnStore {
    private static final String PREFS = "dressup_tryon";
    private static final String KEY = "items";

    public static class Item {
        public String id;
        public String path;
        public String group;
        public long createdAt;
        public boolean favorite;
        public long favoriteAt;
    }

    public static File dir(Context context) {
        File dir = new File(context.getFilesDir(), "tryon_results");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static Item save(Context context, Bitmap bitmap, List<String> names) {
        try {
            String id = "t_" + System.currentTimeMillis();
            File file = new File(dir(context), id + ".jpg");
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            Item item = new Item();
            item.id = id;
            item.path = file.getAbsolutePath();
            item.group = "";
            item.createdAt = System.currentTimeMillis();
            item.favorite = false;
            item.favoriteAt = 0;

            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("id", item.id);
            obj.put("path", item.path);
            obj.put("group", item.group);
            obj.put("createdAt", item.createdAt);
            obj.put("favorite", item.favorite);
            obj.put("favoriteAt", item.favoriteAt);
            obj.put("names", new JSONArray(names));
            array.put(obj);
            prefs.edit().putString(KEY, array.toString()).apply();
            return item;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void setFavorite(Context context, String id, boolean favorite) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (id.equals(obj.optString("id"))) {
                    obj.put("favorite", favorite);
                    obj.put("favoriteAt", favorite ? System.currentTimeMillis() : 0);
                    break;
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static void assignGroup(Context context, java.util.Collection<String> ids, String group) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (ids.contains(obj.optString("id"))) obj.put("group", group);
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static List<String> groups(Context context) {
        List<String> result = new ArrayList<>();
        for (Item item : list(context)) {
            if (item.group != null && !item.group.isEmpty() && !result.contains(item.group)) {
                result.add(item.group);
            }
        }
        return result;
    }

    public static List<Item> ofGroup(Context context, String group) {
        List<Item> result = new ArrayList<>();
        for (Item item : list(context)) if (group.equals(item.group)) result.add(item);
        return result;
    }

    public static List<Item> ungrouped(Context context) {
        List<Item> result = new ArrayList<>();
        for (Item item : list(context)) if (item.group == null || item.group.isEmpty()) result.add(item);
        return result;
    }

    public static List<Item> list(Context context) {
        List<Item> result = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject obj = array.getJSONObject(i);
                Item item = new Item();
                item.id = obj.optString("id");
                item.path = obj.optString("path");
                item.group = obj.optString("group");
                item.createdAt = obj.optLong("createdAt");
                item.favorite = obj.optBoolean("favorite", false);
                item.favoriteAt = obj.optLong("favoriteAt");
                if (new File(item.path).exists()) result.add(item);
            }
        } catch (Exception ignored) {
        }
        return result;
    }
}
