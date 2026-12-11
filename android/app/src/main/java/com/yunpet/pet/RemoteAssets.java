package com.yunpet.pet;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public final class RemoteAssets {
    public static class Item {
        public String id;
        public int slot;
        public String name;
        public String setName;
        public String url;
        public File file;
    }

    private static final List<Item> ITEMS = new ArrayList<>();
    private static boolean syncing = false;
    private static boolean initialized = false;

    public static List<Item> items() {
        return ITEMS;
    }

    public static Item find(String id) {
        for (Item item : ITEMS) if (item.id.equals(id)) return item;
        return null;
    }

    public static void init(Context context) {
        if (initialized) return;
        initialized = true;
        loadCached(context);
        sync(context);
    }

    public static void sync(Context context) {
        sync(context, null);
    }

    public static void sync(Context context, Runnable done) {
        if (syncing) return;
        syncing = true;
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/assets/manifest").openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (conn.getResponseCode() != 200) {
                    conn.disconnect();
                    return;
                }
                StringBuilder body = new StringBuilder();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) body.append(new String(buf, 0, n, "UTF-8"));
                }
                conn.disconnect();
                JSONObject root = new JSONObject(body.toString());
                JSONArray array = root.optJSONArray("items");
                if (array == null) return;
                File dir = new File(context.getFilesDir(), "remote_assets");
                dir.mkdirs();
                List<Item> fresh = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject row = array.optJSONObject(i);
                    if (row == null) continue;
                    String id = row.optString("id");
                    String url = row.optString("url");
                    if (id.isEmpty() || url.isEmpty()) continue;
                    File file = new File(dir, id + ".jpg");
                    if (!file.exists() || file.length() < 100) {
                        if (!download(context, url, file)) continue;
                    }
                    Item item = new Item();
                    item.id = id;
                    item.slot = row.optInt("slot", 0);
                    item.name = row.optString("name", id);
                    item.setName = row.optString("set", "");
                    item.url = url;
                    item.file = file;
                    fresh.add(item);
                }
                synchronized (ITEMS) {
                    ITEMS.clear();
                    ITEMS.addAll(fresh);
                }
                DressupAssets.setRemote(ITEMS);
                saveCached(context, array);
            } catch (Exception ignored) {
            } finally {
                syncing = false;
                if (done != null) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(done);
                }
            }
        }).start();
    }

    private static boolean download(Context context, String url, File file) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(
                    url.startsWith("http") ? url : Config.BASE + url).openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(30000);
            if (conn.getResponseCode() != 200) {
                conn.disconnect();
                return false;
            }
            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            conn.disconnect();
            return file.length() > 100;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static void loadCached(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("remote_assets", Context.MODE_PRIVATE);
        String raw = prefs.getString("items", "");
        if (raw.isEmpty()) return;
        File dir = new File(context.getFilesDir(), "remote_assets");
        List<Item> cached = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject row = array.optJSONObject(i);
                if (row == null) continue;
                String id = row.optString("id");
                File file = new File(dir, id + ".jpg");
                if (!file.exists()) continue;
                Item item = new Item();
                item.id = id;
                item.slot = row.optInt("slot", 0);
                item.name = row.optString("name", id);
                item.setName = row.optString("set", "");
                item.url = row.optString("url", "");
                item.file = file;
                cached.add(item);
            }
        } catch (Exception ignored) {
        }
        synchronized (ITEMS) {
            ITEMS.clear();
            ITEMS.addAll(cached);
        }
        DressupAssets.setRemote(ITEMS);
    }

    private static void saveCached(Context context, JSONArray items) {
        context.getSharedPreferences("remote_assets", Context.MODE_PRIVATE)
                .edit().putString("items", items.toString()).apply();
    }

    private RemoteAssets() {
    }
}
