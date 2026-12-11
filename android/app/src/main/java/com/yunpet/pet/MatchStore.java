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

public class MatchStore {
    private static final String PREFS = "dressup_matches";
    private static final String KEY = "items";

    public static class Item {
        public String id;
        public long createdAt;
        public String playerPath;
        public String tuanziPath;
        public String theme;
        public String tuanziTheme;
        public String playerModel;
        public String tuanziModel;
        public double playerAverage;
        public double tuanziAverage;
        public String winner;
        public String playerComment;
        public String tuanziComment;
        public String tuanziLine;
        public boolean favorite;
        public float[] playerDims = new float[4];
        public float[] tuanziDims = new float[4];
    }

    public static File dir(Context context) {
        File dir = new File(context.getFilesDir(), "dressup_matches");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static Item save(Context context, Bitmap player, Bitmap tuanzi, JSONObject judge,
                            String theme, String tuanziTheme, String playerModel, String tuanziModel) {
        try {
            String id = "match_" + System.currentTimeMillis();
            File playerFile = new File(dir(context), id + "_player.jpg");
            File tuanziFile = new File(dir(context), id + "_tuanzi.jpg");
            try (FileOutputStream out = new FileOutputStream(playerFile)) {
                player.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            try (FileOutputStream out = new FileOutputStream(tuanziFile)) {
                tuanzi.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }

            JSONObject p = judge.getJSONObject("player");
            JSONObject t = judge.getJSONObject("tuanzi");
            Item item = new Item();
            item.id = id;
            item.createdAt = System.currentTimeMillis();
            item.playerPath = playerFile.getAbsolutePath();
            item.tuanziPath = tuanziFile.getAbsolutePath();
            item.theme = theme;
            item.tuanziTheme = tuanziTheme;
            item.playerModel = playerModel;
            item.tuanziModel = tuanziModel;
            item.playerAverage = p.optDouble("average");
            item.tuanziAverage = t.optDouble("average");
            item.winner = judge.optString("winner", "tie");
            item.playerComment = p.optString("comment");
            item.tuanziComment = t.optString("comment");
            item.tuanziLine = "";
            item.favorite = false;
            item.playerDims = dims(p);
            item.tuanziDims = dims(t);

            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            array.put(toJson(item));
            prefs.edit().putString(KEY, array.toString()).apply();
            return item;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static float[] dims(JSONObject obj) {
        return new float[]{
                (float) obj.optDouble("theme"),
                (float) obj.optDouble("color"),
                (float) obj.optDouble("detail"),
                (float) obj.optDouble("story")
        };
    }

    private static JSONObject toJson(Item item) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("id", item.id);
        obj.put("createdAt", item.createdAt);
        obj.put("playerPath", item.playerPath);
        obj.put("tuanziPath", item.tuanziPath);
        obj.put("theme", item.theme);
        obj.put("tuanziTheme", item.tuanziTheme);
        obj.put("playerModel", item.playerModel);
        obj.put("tuanziModel", item.tuanziModel);
        obj.put("playerAverage", item.playerAverage);
        obj.put("tuanziAverage", item.tuanziAverage);
        obj.put("winner", item.winner);
        obj.put("playerComment", item.playerComment);
        obj.put("tuanziComment", item.tuanziComment);
        obj.put("tuanziLine", item.tuanziLine);
        obj.put("favorite", item.favorite);
        obj.put("playerDims", toArray(item.playerDims));
        obj.put("tuanziDims", toArray(item.tuanziDims));
        return obj;
    }

    private static JSONArray toArray(float[] values) throws Exception {
        JSONArray array = new JSONArray();
        for (float value : values) array.put(value);
        return array;
    }

    public static void setTuanziLine(Context context, String id, String line) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                if (id.equals(obj.optString("id"))) {
                    obj.put("tuanziLine", line);
                    break;
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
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
                    break;
                }
            }
            prefs.edit().putString(KEY, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static List<Item> favorites(Context context) {
        List<Item> result = new ArrayList<>();
        for (Item item : list(context)) if (item.favorite) result.add(item);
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
                item.createdAt = obj.optLong("createdAt");
                item.playerPath = obj.optString("playerPath");
                item.tuanziPath = obj.optString("tuanziPath");
                item.theme = obj.optString("theme");
                item.tuanziTheme = obj.optString("tuanziTheme");
                item.playerModel = obj.optString("playerModel");
                item.tuanziModel = obj.optString("tuanziModel");
                item.playerAverage = obj.optDouble("playerAverage");
                item.tuanziAverage = obj.optDouble("tuanziAverage");
                item.winner = obj.optString("winner");
                item.playerComment = obj.optString("playerComment");
                item.tuanziComment = obj.optString("tuanziComment");
                item.tuanziLine = obj.optString("tuanziLine");
                item.favorite = obj.optBoolean("favorite", false);
                item.playerDims = fromArray(obj.optJSONArray("playerDims"));
                item.tuanziDims = fromArray(obj.optJSONArray("tuanziDims"));
                if (new File(item.playerPath).exists() && new File(item.tuanziPath).exists()) {
                    result.add(item);
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private static float[] fromArray(JSONArray array) {
        float[] values = new float[4];
        if (array == null) return values;
        for (int i = 0; i < Math.min(4, array.length()); i++) {
            values[i] = (float) array.optDouble(i);
        }
        return values;
    }
}
