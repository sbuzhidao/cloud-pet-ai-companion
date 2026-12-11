package com.yunpet.pet;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class CloudSync {
    public static void sync(Context context) {
        new Thread(() -> {
            try {
                JSONObject snapshot = new JSONObject();

                JSONArray game = new JSONArray();
                for (MatchStore.Item item : MatchStore.list(context)) {
                    JSONObject row = new JSONObject();
                    row.put("id", item.id);
                    row.put("image", dataUrl(item.playerPath));
                    row.put("score", Math.round(item.playerAverage * 100));
                    row.put("favorite", item.favorite);
                    row.put("createdAt", item.createdAt);
                    game.put(row);
                }
                snapshot.put("gameWardrobe", game);

                JSONArray fitting = new JSONArray();
                for (TryOnStore.Item item : TryOnStore.list(context)) {
                    JSONObject row = new JSONObject();
                    row.put("id", item.id);
                    row.put("image", dataUrl(item.path));
                    row.put("group", item.group);
                    row.put("favorite", item.favorite);
                    row.put("createdAt", item.createdAt);
                    fitting.put(row);
                }
                snapshot.put("fittingWardrobe", fitting);

                JSONArray materials = new JSONArray();
                for (MaterialStore.Item item : MaterialStore.list(context)) {
                    JSONObject row = new JSONObject();
                    row.put("id", item.id);
                    row.put("image", dataUrl(item.cardPath == null || item.cardPath.isEmpty() ? item.path : item.cardPath));
                    row.put("category", item.category);
                    row.put("name", item.name);
                    row.put("remoteId", item.remoteId);
                    row.put("addedBy", item.addedBy);
                    materials.put(row);
                }
                snapshot.put("materials", materials);

                JSONArray diary = new JSONArray();
                for (MatchStore.Item item : MatchStore.list(context)) {
                    JSONObject row = new JSONObject();
                    row.put("id", item.id);
                    row.put("player", dataUrl(item.playerPath));
                    row.put("tuanzi", dataUrl(item.tuanziPath));
                    row.put("theme", item.theme);
                    row.put("winner", item.winner);
                    row.put("playerAverage", item.playerAverage);
                    row.put("tuanziAverage", item.tuanziAverage);
                    row.put("playerComment", item.playerComment);
                    row.put("tuanziComment", item.tuanziComment);
                    row.put("tuanziLine", item.tuanziLine);
                    row.put("createdAt", item.createdAt);
                    diary.put(row);
                }
                snapshot.put("diary", diary);

                JSONObject payload = new JSONObject();
                payload.put("snapshot", snapshot);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/sync").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(90000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private static String dataUrl(String path) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            if (bitmap == null) return "";
            int max = 1536;
            if (bitmap.getWidth() > max || bitmap.getHeight() > max) {
                float ratio = Math.min((float) max / bitmap.getWidth(), (float) max / bitmap.getHeight());
                bitmap = Bitmap.createScaledBitmap(bitmap,
                        Math.round(bitmap.getWidth() * ratio),
                        Math.round(bitmap.getHeight() * ratio), true);
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, buffer);
            return "data:image/jpeg;base64,"
                    + android.util.Base64.encodeToString(buffer.toByteArray(), android.util.Base64.NO_WRAP);
        } catch (Exception ignored) {
            return "";
        }
    }
}
