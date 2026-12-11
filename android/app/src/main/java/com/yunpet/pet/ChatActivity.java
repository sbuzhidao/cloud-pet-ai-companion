package com.yunpet.pet;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Base64;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ChatActivity extends Activity {
    private final Handler main = new Handler(Looper.getMainLooper());
    private LinearLayout messages;
    private ScrollView scroll;
    private EditText input;
    private String thread = "pet";
    private MediaPlayer player;
    private int speechGeneration = 0;
    private int lastKeeperId = 0;
    private TextView tabPet;
    private TextView tabKeeper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFF8F3);
        int statusBar = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int topInset = statusBar > 0 ? getResources().getDimensionPixelSize(statusBar) : dp(24);
        int navBar = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        int bottomInset = navBar > 0 ? getResources().getDimensionPixelSize(navBar) : 0;
        root.setPadding(0, topInset, 0, bottomInset);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(8), dp(14), dp(8));
        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(28);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(4), 0, dp(14), 0);
        back.setOnClickListener(v -> finish());
        header.addView(back);
        tabPet = new TextView(this);
        tabPet.setText("团子");
        tabPet.setTextSize(16);
        tabPet.setTextColor(0xFF8A5A5A);
        tabPet.setPadding(dp(8), dp(6), dp(10), dp(6));
        tabPet.setOnClickListener(v -> switchThread("pet"));
        header.addView(tabPet);
        tabKeeper = new TextView(this);
        tabKeeper.setText("他");
        tabKeeper.setTextSize(16);
        tabKeeper.setTextColor(0xFFB08A9A);
        tabKeeper.setPadding(dp(8), dp(6), dp(10), dp(6));
        tabKeeper.setOnClickListener(v -> switchThread("keeper"));
        header.addView(tabKeeper);
        TextView title = new TextView(this);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView clear = new TextView(this);
        clear.setText("清空");
        clear.setTextSize(12);
        clear.setTextColor(0xFFA07A7A);
        clear.setPadding(dp(10), dp(8), dp(8), dp(8));
        clear.setOnClickListener(v -> clearChat());
        header.addView(clear);
        root.addView(header);

        scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(14), dp(6), dp(14), dp(12));
        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(12), dp(14));
        input = new EditText(this);
        input.setHint("和团子说点什么…");
        input.setTextSize(14);
        input.setSingleLine(false);
        input.setMaxLines(3);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setBackground(round(0xFFFFFDFB, 20));
        input.setPadding(dp(14), dp(8), dp(14), dp(8));
        row.addView(input, new LinearLayout.LayoutParams(0, dp(46), 1f));
        Button imageButton = new Button(this);
        imageButton.setText("图片");
        imageButton.setTextSize(12);
        imageButton.setTextColor(0xFF8A5A5A);
        imageButton.setBackground(round(0xFFFFFDFB, 18));
        imageButton.setOnClickListener(v -> pickImage());
        row.addView(imageButton, new LinearLayout.LayoutParams(dp(58), dp(46)));
        Button send = new Button(this);
        send.setText("发送");
        send.setTextSize(13);
        send.setTextColor(Color.WHITE);
        send.setBackground(round(0xFFE9A0B2, 22));
        send.setOnClickListener(v -> send());
        row.addView(send, new LinearLayout.LayoutParams(dp(68), dp(46)));
        root.addView(row);

        setContentView(root);
        load();
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), 0x22D98CA8);
        return d;
    }

    private void markAllSeen() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/messages/seen-all").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                c.getOutputStream().write("{}".getBytes("UTF-8"));
                c.getResponseCode();
                c.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void load() {
        new Thread(() -> {
            try {
                String endpoint = "keeper".equals(thread) ? "/api/messages?since=0" : "/api/chat?thread=pet";
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + endpoint).openConnection();
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (c.getResponseCode() != 200) return;
                StringBuilder b = new StringBuilder();
                try (InputStream in = c.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n, "UTF-8"));
                }
                c.disconnect();
                JSONArray items = new JSONObject(b.toString()).optJSONArray("items");
                if ("keeper".equals(thread)) markAllSeen();
                main.post(() -> {
                    messages.removeAllViews();
                    if (items == null) return;
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.optJSONObject(i);
                        if (item == null) continue;
                        if ("keeper".equals(thread)) {
                            lastKeeperId = item.optInt("id", lastKeeperId);
                            addBubble("keeper", item.optString("text", ""));
                            if (!item.optString("reply", "").isEmpty()) addBubble("user", item.optString("reply", ""));
                        } else {
                            String image = item.optString("image", "");
                            if (!image.isEmpty()) addImageFromUrl(image, item.optString("role", "user"));
                            else addBubble(item.optString("role", "pet"), item.optString("text", ""));
                        }
                    }
                    scrollDown();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private TextView addBubble(String role, String text) {
        if (text == null || text.isEmpty() || "null".equals(text)) return null;
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(14);
        bubble.setTextColor(0xFF4F3E3B);
        bubble.setPadding(dp(14), dp(10), dp(14), dp(10));
        bubble.setBackground(round("user".equals(role) ? 0xFFFFE4EC : 0xFFFFFDFB, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = "user".equals(role) ? Gravity.END : Gravity.START;
        lp.setMargins(0, dp(4), 0, dp(4));
        lp.leftMargin = "user".equals(role) ? dp(40) : 0;
        lp.rightMargin = "user".equals(role) ? 0 : dp(40);
        messages.addView(bubble, lp);
        return bubble;
    }

    private void pickImage() {
        if (!"pet".equals(thread)) {
            Toast.makeText(this, "这里只能和团子发图片", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, 1001);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 1001 || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) return;
            addImageBubble(bitmap, "user");
            scrollDown();
            sendImage(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "这张图打不开", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendImage(Bitmap bitmap) {
        new Thread(() -> {
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                String data = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/chat/image").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(10000);
                c.setReadTimeout(30000);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                JSONObject body = new JSONObject();
                body.put("image", data);
                try (OutputStream o = c.getOutputStream()) {
                    o.write(body.toString().getBytes("UTF-8"));
                }
                if (c.getResponseCode() != 200) throw new Exception("http");
                StringBuilder b = new StringBuilder();
                try (InputStream in = c.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n, "UTF-8"));
                }
                c.disconnect();
                JSONObject reply = new JSONObject(b.toString()).optJSONObject("reply");
                String text = reply == null ? "" : reply.optString("text", "");
                main.postDelayed(() -> {
                    if (!text.isEmpty()) addBubble("pet", text);
                    scrollDown();
                    if (!text.isEmpty()) speak(text);
                }, 1300L);
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "图片没发出去", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void addImageFromUrl(String image, String role) {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + image).openConnection();
                try (InputStream in = c.getInputStream()) {
                    Bitmap bitmap = BitmapFactory.decodeStream(in);
                    if (bitmap != null) main.post(() -> addImageBubble(bitmap, role));
                }
                c.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void addImageBubble(Bitmap bitmap, String role) {
        ImageView view = new ImageView(this);
        view.setImageBitmap(bitmap);
        view.setAdjustViewBounds(true);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int maxW = dp(190);
        int w = Math.min(maxW, bitmap.getWidth());
        int h = (int)((float)bitmap.getHeight() * w / Math.max(1, bitmap.getWidth()));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
        lp.gravity = "user".equals(role) ? Gravity.END : Gravity.START;
        lp.setMargins(0, dp(4), 0, dp(4));
        view.setBackground(round(0xFFFFFDFB, 14));
        messages.addView(view, lp);
    }

    private void send() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        input.setText("");
        if ("keeper".equals(thread)) {
            sendKeeperReply(text);
            return;
        }
        addBubble("user", text);
        scrollDown();
        TextView streamBubble = addBubble("pet", "…");
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/chat/stream").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(8000);
                c.setReadTimeout(70000);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                JSONObject body = new JSONObject();
                body.put("text", text);
                try (OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes("UTF-8"));
                }
                if (c.getResponseCode() != 200) throw new Exception("http");
                final StringBuilder answer = new StringBuilder();
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.startsWith("data:")) continue;
                        String payload = line.substring(5).trim();
                        if (payload.isEmpty()) continue;
                        JSONObject event = new JSONObject(payload);
                        if (event.has("delta")) {
                            answer.append(event.optString("delta", ""));
                            main.post(() -> {
                                if (streamBubble != null) streamBubble.setText(answer.toString());
                                scrollDown();
                            });
                        }
                        if (event.optBoolean("done")) {
                            JSONObject reply = event.optJSONObject("reply");
                            if (reply != null && !reply.optString("text", "").isEmpty()) {
                                answer.setLength(0);
                                answer.append(reply.optString("text", ""));
                            }
                        }
                    }
                }
                c.disconnect();
                String finalAnswer = answer.toString();
                main.post(() -> {
                    if (streamBubble != null) streamBubble.setText(finalAnswer);
                    scrollDown();
                    speak(finalAnswer);
                });
            } catch (Exception e) {
                main.post(() -> {
                    if (streamBubble != null) streamBubble.setText("没连上，再试一次");
                    Toast.makeText(this, "没连上，再试一次", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void speak(String text) {
        if (text == null || text.trim().isEmpty()) return;
        try {
            Intent intent = new Intent(this, PetService.class)
                    .setAction(PetService.ACTION_SPEAK_TEXT)
                    .putExtra("text", text);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent);
            else startService(intent);
        } catch (Exception ignored) {
        }
    }

    private void stopPlayer() {
        if (player != null) {
            try {
                player.stop();
            } catch (Exception ignored) {
            }
            try {
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }
    }

    private void sendKeeperReply(String text) {
        addBubble("user", text);
        new Thread(() -> {
            try {
                if (lastKeeperId <= 0) return;
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/messages/reply").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                JSONObject body = new JSONObject();
                body.put("id", lastKeeperId);
                body.put("text", text);
                try (java.io.OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes("UTF-8"));
                }
                c.getResponseCode();
                c.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void switchThread(String value) {
        if (value.equals(thread)) return;
        thread = value;
        tabPet.setTextColor("pet".equals(thread) ? 0xFF8A5A5A : 0xFFB08A9A);
        tabKeeper.setTextColor("keeper".equals(thread) ? 0xFF8A5A5A : 0xFFB08A9A);
        input.setHint("keeper".equals(thread) ? "回他一句…" : "和团子说点什么…");
        load();
    }

    private void clearChat() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/chat/clear").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                c.getOutputStream().write("{}".getBytes("UTF-8"));
                c.getResponseCode();
                c.disconnect();
                main.post(() -> {
                    messages.removeAllViews();
                    Toast.makeText(this, "清空啦", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void scrollDown() {
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    protected void onDestroy() {
        speechGeneration++;
        stopPlayer();
        try {
            Intent bubble = new Intent(this, PetService.class).setAction(PetService.ACTION_SPEECH_TO_BUBBLE);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(bubble);
            else startService(bubble);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
