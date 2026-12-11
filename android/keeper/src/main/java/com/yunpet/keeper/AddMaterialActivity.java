package com.yunpet.keeper;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AddMaterialActivity extends Activity {
    private static final int PICK = 301;
    private static final String[] CATEGORIES = {"头饰", "裙子", "鞋子", "配饰"};
    private ImageView preview;
    private EditText nameInput;
    private TextView categoryView;
    private String category = "裙子";
    private Bitmap selected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(24));
        page.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(page);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(30);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(6), 0, dp(10), 0);
        back.setOnClickListener(v -> finish());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("给她添衣");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView hint = new TextView(this);
        hint.setText("上传一张真实衣服照片，她打开搭配图库时会看到。");
        hint.setTextSize(12);
        hint.setTextColor(0xFFB08A9A);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(4), 0, dp(12));
        page.addView(hint);

        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x22D98C9A);
        preview.setBackground(bg);
        page.addView(preview, new LinearLayout.LayoutParams(-1, dp(330)));

        Button pick = pill("选择衣服照片", 0xFFD98C9A, 0xFFFFFFFF);
        pick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "选择真实衣服"), PICK);
        });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(46));
        pp.topMargin = dp(14);
        page.addView(pick, pp);

        categoryView = new TextView(this);
        categoryView.setText("类别：" + category + "  ›");
        categoryView.setTextSize(14);
        categoryView.setTextColor(0xFF8A5A5A);
        categoryView.setGravity(Gravity.CENTER);
        GradientDrawable cb = new GradientDrawable();
        cb.setColor(0xFFFFFFFF);
        cb.setCornerRadius(dp(18));
        cb.setStroke(dp(1), 0x33D98C9A);
        categoryView.setBackground(cb);
        categoryView.setOnClickListener(v -> chooseCategory());
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(44));
        cp.topMargin = dp(10);
        page.addView(categoryView, cp);

        nameInput = new EditText(this);
        nameInput.setHint("给她起个名字（可不填）");
        nameInput.setSingleLine(true);
        nameInput.setTextSize(14);
        page.addView(nameInput, new LinearLayout.LayoutParams(-1, dp(54)));

        Button upload = pill("上传给她", 0xFFF2C14E, 0xFFFFFFFF);
        upload.setOnClickListener(v -> upload());
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(-1, dp(48));
        up.topMargin = dp(10);
        page.addView(upload, up);

        setContentView(scroll);
    }

    private void chooseCategory() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("这是哪一类？")
                .setItems(CATEGORIES, (dialog, which) -> {
                    category = CATEGORIES[which];
                    categoryView.setText("类别：" + category + "  ›");
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                selected = BitmapFactory.decodeStream(in);
                if (in != null) in.close();
                preview.setImageBitmap(selected);
            } catch (Exception e) {
                Toast.makeText(this, "这张图读不出来", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void upload() {
        if (selected == null) {
            Toast.makeText(this, "先选一张衣服照片", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences prefs = getSharedPreferences("keeper", MODE_PRIVATE);
        String base = KeeperServer.base(this);
        String token = prefs.getString("token", "");
        if (token.trim().isEmpty()) {
            Toast.makeText(this, "先在「我的」保存 KEEPER_TOKEN", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "正在上传…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                Bitmap scaled = selected;
                int max = 1200;
                if (scaled.getWidth() > max || scaled.getHeight() > max) {
                    float ratio = Math.min((float) max / scaled.getWidth(), (float) max / scaled.getHeight());
                    scaled = Bitmap.createScaledBitmap(scaled,
                            Math.round(scaled.getWidth() * ratio),
                            Math.round(scaled.getHeight() * ratio), true);
                }
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, buffer);
                JSONObject payload = new JSONObject();
                payload.put("category", category);
                payload.put("name", nameInput.getText().toString().trim());
                payload.put("data", "data:image/jpeg;base64,"
                        + android.util.Base64.encodeToString(buffer.toByteArray(), android.util.Base64.NO_WRAP));
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        base + "/api/dressup/materials").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(60000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                int code = conn.getResponseCode();
                conn.disconnect();
                runOnUiThread(() -> {
                    if (code == 200) {
                        Toast.makeText(this, "已上传，她打开图库就能看到", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "上传失败（" + code + "）", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "上传失败，检查网络", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private Button pill(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(fg);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setCornerRadius(dp(24));
        b.setBackground(shape);
        return b;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
