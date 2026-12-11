package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollectionActivity extends Activity {

    private static final int REQ_IMAGE = 2001;
    private static final String[] TYPES = {"wardrobe", "cosmetics", "camera"};
    private static final String[] TYPE_NAMES = {"衣柜", "化妆品", "相机"};
    private static final String[] COLORS = {
            "#F7A8B8", "#F6C6A8", "#F6E3A1", "#BFE3D0",
            "#BFD7EA", "#D8C7EA", "#C9C2C2", "#E86A6A",
            "#7FBF8F", "#A78BC8",
    };

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Map<String, Bitmap> imageCache = new HashMap<>();
    private final List<JSONObject> items = new ArrayList<>();
    private final List<JSONObject> statuses = new ArrayList<>();
    private SharedPreferences prefs;
    private boolean compact;
    private String currentType = "wardrobe";
    private String searchText = "";
    private String filterStatus = "";
    private int sortMode = 0;
    private LinearLayout list;
    private TextView totalView;
    private JSONObject editing;
    private Uri selectedImage;
    private ImageView editorImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("keeper", MODE_PRIVATE);
        compact = getIntent().getBooleanExtra("compact", false);
        buildUi();
        load();
    }

    private void buildUi() {
        if (compact) {
            buildCompactUi();
            return;
        }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFF8F3);
        root.setPadding(dp(14), dp(14), dp(14), dp(8));

        TextView title = new TextView(this);
        title.setText("收藏");
        title.setTextSize(24);
        title.setTextColor(0xFF6B4A4A);
        root.addView(title);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < TYPES.length; i++) {
            Button tab = new Button(this);
            tab.setText(TYPE_NAMES[i]);
            tab.setTextSize(12);
            final String type = TYPES[i];
            tab.setOnClickListener(v -> {
                currentType = type;
                load();
            });
            tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(44), 1f));
        }
        root.addView(tabs);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);

        EditText search = new EditText(this);
        search.setHint("搜名字 / 分类 / 备注");
        search.setTextSize(13);
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchText = s.toString().trim();
                render();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        controls.addView(search, new LinearLayout.LayoutParams(0, dp(42), 1f));

        Button filter = new Button(this);
        filter.setText(filterStatus.isEmpty() ? "状态" : statusName(filterStatus));
        filter.setTextSize(11);
        filter.setOnClickListener(v -> pickFilter(filter));
        controls.addView(filter, new LinearLayout.LayoutParams(dp(76), dp(42)));

        Button sort = new Button(this);
        sort.setText(sortLabel());
        sort.setTextSize(11);
        sort.setOnClickListener(v -> {
            sortMode = (sortMode + 1) % 3;
            sort.setText(sortLabel());
            render();
        });
        controls.addView(sort, new LinearLayout.LayoutParams(dp(76), dp(42)));
        root.addView(controls);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        totalView = new TextView(this);
        totalView.setTextSize(13);
        totalView.setTextColor(0xFFE85D75);
        head.addView(totalView, new LinearLayout.LayoutParams(0, dp(44), 1f));

        Button add = new Button(this);
        add.setText("添加");
        add.setTextSize(12);
        add.setOnClickListener(v -> showEditor(null));
        head.addView(add);
        root.addView(head);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    private void buildCompactUi() {
        FrameLayout scrim = new FrameLayout(this);
        scrim.setBackgroundColor(0x55000000);
        scrim.setOnClickListener(v -> finish());

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        bg.setColor(0xFFFFF8F3);
        bg.setStroke(dp(1), 0x33D98CA8);
        panel.setBackground(bg);
        panel.setOnClickListener(v -> {
        });

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("收藏");
        title.setTextSize(17);
        title.setTextColor(0xFF6B4A4A);
        header.addView(title, new LinearLayout.LayoutParams(0, dp(32), 1f));

        TextView expand = new TextView(this);
        expand.setText("⛶");
        expand.setTextSize(20);
        expand.setTextColor(0xFFE85D75);
        expand.setGravity(Gravity.CENTER);
        expand.setOnClickListener(v -> switchFull());
        header.addView(expand, new LinearLayout.LayoutParams(dp(42), dp(32)));
        panel.addView(header);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < TYPES.length; i++) {
            TextView tab = new TextView(this);
            tab.setText(TYPE_NAMES[i]);
            tab.setTextSize(11);
            tab.setGravity(Gravity.CENTER);
            tab.setTextColor(TYPES[i].equals(currentType)
                    ? 0xFFE85D75 : 0xFF8A5A5A);
            final String type = TYPES[i];
            tab.setOnClickListener(v -> {
                currentType = type;
                for (int j = 0; j < tabs.getChildCount(); j++) {
                    tabs.getChildAt(j).setAlpha(j == indexOf(type) ? 1f : 0.5f);
                }
                load();
            });
            tab.setAlpha(TYPES[i].equals(currentType) ? 1f : 0.5f);
            tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(30), 1f));
        }
        panel.addView(tabs);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int panelWidth = Math.min(dp(330), screenWidth - dp(24));
        int panelHeight = Math.min(dp(460), screenHeight - dp(100));
        scrim.addView(panel, new FrameLayout.LayoutParams(panelWidth, panelHeight,
                Gravity.CENTER));
        setContentView(scrim);
    }

    private void switchFull() {
        Intent intent = new Intent(this, CollectionActivity.class);
        intent.putExtra("compact", false);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (compact) {
            finish();
        } else {
            finishAndRemoveTask();
        }
    }

    private void load() {
        new Thread(() -> {
            try {
                String raw = request("GET",
                        "/api/collections?type=" + currentType, null);
                JSONObject data = new JSONObject(afterNewline(raw));
                JSONArray array = data.optJSONArray("items");
                JSONArray stat = data.optJSONArray("statuses");

                items.clear();
                statuses.clear();
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject item = array.optJSONObject(i);
                        if (item != null) items.add(item);
                    }
                }
                if (stat != null) {
                    for (int i = 0; i < stat.length(); i++) {
                        JSONObject item = stat.optJSONObject(i);
                        if (item != null) statuses.add(item);
                    }
                }
                main.post(this::render);
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "收藏读取失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private List<JSONObject> visibleItems() {
        List<JSONObject> result = new ArrayList<>();
        String query = searchText.toLowerCase();
        for (JSONObject item : items) {
            if (!filterStatus.isEmpty()
                    && !filterStatus.equals(item.optString("statusId"))) {
                continue;
            }
            if (!query.isEmpty()) {
                String text = (item.optString("name", "") + " "
                        + item.optString("category", "") + " "
                        + item.optString("note", "")).toLowerCase();
                if (!text.contains(query)) continue;
            }
            result.add(item);
        }

        Collections.sort(result, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject a, JSONObject b) {
                if (sortMode == 1) {
                    return Double.compare(b.optDouble("price", 0),
                            a.optDouble("price", 0));
                }
                if (sortMode == 2) {
                    return a.optString("name", "").compareTo(
                            b.optString("name", ""));
                }
                return b.optString("createdAt", "").compareTo(
                        a.optString("createdAt", ""));
            }
        });
        return result;
    }

    private String sortLabel() {
        if (sortMode == 1) return "价格↓";
        if (sortMode == 2) return "名称";
        return "最新";
    }

    private void pickFilter(Button button) {
        String[] labels = new String[statuses.size() + 1];
        labels[0] = "全部状态";
        for (int i = 0; i < statuses.size(); i++) {
            labels[i + 1] = statuses.get(i).optString("name", "");
        }
        new AlertDialog.Builder(this)
                .setTitle("筛选状态")
                .setItems(labels, (d, which) -> {
                    filterStatus = which == 0 ? ""
                            : statuses.get(which - 1).optString("id", "");
                    button.setText(filterStatus.isEmpty()
                            ? "状态" : statusName(filterStatus));
                    render();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void render() {
        if (compact) {
            renderCompact();
            return;
        }
        list.removeAllViews();
        List<JSONObject> visible = visibleItems();
        double total = 0;
        for (JSONObject item : visible) {
            total += item.optDouble("price", 0);
        }
        totalView.setText(TYPE_NAMES[indexOf(currentType)] + "总价  ¥"
                + String.format("%.2f", total) + "  ·  " + visible.size() + " 件");

        if (visible.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(items.isEmpty()
                    ? "还没有收藏。点右上角「添加」。"
                    : "没有符合筛选的收藏。");
            empty.setTextSize(12);
            empty.setTextColor(0x998A5A5A);
            empty.setPadding(0, dp(20), 0, 0);
            list.addView(empty);
            return;
        }

        for (JSONObject item : visible) {
            list.addView(card(item));
        }
    }

    private void renderCompact() {
        list.removeAllViews();
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("还没有收藏\n点右上角 ⛶ 去添加");
            empty.setTextSize(12);
            empty.setTextColor(0x998A5A5A);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(40), 0, 0);
            list.addView(empty);
            return;
        }

        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                list.addView(row);
            }

            JSONObject item = items.get(i);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setOnClickListener(v -> switchFull());

            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackgroundColor(0xFFFFF0F5);
            cell.addView(image, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(132)));
            loadImage(item.optString("image", ""), image);

            TextView name = new TextView(this);
            name.setText(item.optString("name", "未命名"));
            name.setTextSize(11);
            name.setTextColor(0xFF5A4444);
            name.setMaxLines(1);
            name.setGravity(Gravity.CENTER);
            name.setPadding(0, dp(5), 0, dp(5));
            cell.addView(name);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            params.setMargins(dp(3), dp(3), dp(3), dp(7));
            row.addView(cell, params);
        }

        if (items.size() % 2 == 1) {
            View filler = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, 1, 1f);
            params.setMargins(dp(3), 0, dp(3), 0);
            row.addView(filler, params);
        }
    }

    private View card(JSONObject item) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(8), dp(8), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(0xFFFFFDFB);
        bg.setStroke(dp(1), 0x1FA97C5B);
        row.setBackground(bg);
        row.setOnClickListener(v -> showEditor(item));

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundColor(0xFFFFF0F5);
        row.addView(image, new LinearLayout.LayoutParams(dp(84), dp(84)));
        loadImage(item.optString("image", ""), image);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(10), 0, 0, 0);

        TextView name = new TextView(this);
        name.setText(item.optString("name", "未命名"));
        name.setTextSize(15);
        name.setTextColor(0xFF4A3A3A);
        info.addView(name);

        TextView price = new TextView(this);
        price.setText("¥" + item.optDouble("price", 0)
                + "  ·  " + item.optString("category", "未分类"));
        price.setTextSize(11);
        price.setTextColor(0xFF8A5A5A);
        price.setPadding(0, dp(3), 0, 0);
        info.addView(price);

        TextView status = new TextView(this);
        JSONObject statusObj = findStatus(item.optString("statusId", "owned"));
        status.setText("● " + (statusObj == null ? "已拥有"
                : statusObj.optString("name", "已拥有"))
                + (item.optBoolean("private") ? "  ·  私密" : ""));
        status.setTextSize(11);
        try {
            status.setTextColor(Color.parseColor(statusObj == null
                    ? "#F7A8B8" : statusObj.optString("color", "#F7A8B8")));
        } catch (Exception e) {
            status.setTextColor(0xFFE85D75);
        }
        status.setPadding(0, dp(4), 0, 0);
        info.addView(status);

        row.addView(info, new LinearLayout.LayoutParams(0, dp(84), 1f));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        row.setLayoutParams(params);
        return row;
    }

    private void showEditor(JSONObject item) {
        editing = item;
        selectedImage = null;
        Dialog dialog = new Dialog(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(12), dp(16), dp(12));
        scroll.addView(form, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText(item == null ? "添加" + TYPE_NAMES[indexOf(currentType)] : "编辑");
        title.setTextSize(20);
        title.setTextColor(0xFF6B4A4A);
        form.addView(title);

        editorImage = new ImageView(this);
        editorImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        editorImage.setBackgroundColor(0xFFFFF0F5);
        form.addView(editorImage, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(180)));
        if (item != null) loadImage(item.optString("image", ""), editorImage);

        Button pick = new Button(this);
        pick.setText("选择照片");
        pick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, REQ_IMAGE);
        });
        form.addView(pick);

        EditText name = addField(form, "名字", item == null ? "" : item.optString("name"));
        EditText price = addField(form, "价格（可空）",
                item == null ? "" : String.valueOf(item.optDouble("price", 0)));
        price.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText category;
        if ("wardrobe".equals(currentType)) {
            category = addField(form, "分类", item == null ? "" : item.optString("category"));
        } else {
            category = null;
        }
        EditText note = addField(form, "备注", item == null ? "" : item.optString("note"));

        final String[] statusId = {item == null ? "owned" : item.optString("statusId", "owned")};
        Button statusButton = new Button(this);
        statusButton.setText(statusName(statusId[0]) + "  ▾");
        statusButton.setOnClickListener(v -> pickStatus(statusId, statusButton));
        form.addView(statusButton);

        Button newStatus = new Button(this);
        newStatus.setText("新建状态 / 颜色");
        newStatus.setOnClickListener(v -> newStatus(statusId, statusButton));
        form.addView(newStatus);

        CheckBox privateBox = new CheckBox(this);
        privateBox.setText("私密（keeper 看不到）");
        privateBox.setChecked(item != null && item.optBoolean("private"));
        form.addView(privateBox);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button save = new Button(this);
        save.setText("保存");
        save.setOnClickListener(v -> {
            String nameText = name.getText().toString().trim();
            if (nameText.isEmpty()) {
                Toast.makeText(this, "名字不能空", Toast.LENGTH_SHORT).show();
                return;
            }
            saveItem(dialog, item, nameText, price.getText().toString(),
                    category == null ? "" : category.getText().toString(),
                    note.getText().toString(),
                    statusId[0], privateBox.isChecked());
        });
        buttons.addView(save, new LinearLayout.LayoutParams(0, dp(46), 1f));

        if (item != null) {
            Button delete = new Button(this);
            delete.setText("删除");
            delete.setOnClickListener(v -> {
                dialog.dismiss();
                deleteItem(item.optInt("id", 0));
            });
            buttons.addView(delete, new LinearLayout.LayoutParams(0, dp(46), 1f));
        }

        Button cancel = new Button(this);
        cancel.setText("取消");
        cancel.setOnClickListener(v -> dialog.dismiss());
        buttons.addView(cancel, new LinearLayout.LayoutParams(0, dp(46), 1f));
        form.addView(buttons);

        dialog.setContentView(scroll);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(680));
        }
    }

    private EditText addField(LinearLayout form, String hint, String value) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setText(value);
        field.setTextSize(14);
        form.addView(field, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private void pickStatus(String[] statusId, Button button) {
        String[] labels = new String[statuses.size()];
        for (int i = 0; i < statuses.size(); i++) {
            labels[i] = statuses.get(i).optString("name", "");
        }
        new AlertDialog.Builder(this)
                .setTitle("选择状态")
                .setItems(labels, (d, which) -> {
                    statusId[0] = statuses.get(which).optString("id", "owned");
                    button.setText(statusName(statusId[0]) + "  ▾");
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void newStatus(String[] statusId, Button button) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        EditText name = addField(form, "状态名，比如：已送洗", "");
        final String[] color = {COLORS[0]};

        LinearLayout colors = new LinearLayout(this);
        colors.setOrientation(LinearLayout.HORIZONTAL);
        for (String value : COLORS) {
            View dot = new View(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.parseColor(value));
            dot.setBackground(bg);
            dot.setOnClickListener(v -> color[0] = value);
            colors.addView(dot, new LinearLayout.LayoutParams(dp(30), dp(30)));
        }
        form.addView(colors);

        new AlertDialog.Builder(this)
                .setTitle("新建状态")
                .setView(form)
                .setPositiveButton("保存", (d, w) -> {
                    String text = name.getText().toString().trim();
                    if (text.isEmpty()) return;
                    new Thread(() -> {
                        try {
                            JSONObject body = new JSONObject();
                            body.put("name", text);
                            body.put("color", color[0]);
                            request("POST", "/api/statuses", body);
                            main.post(() -> {
                                load();
                                Toast.makeText(this, "状态已添加", Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            main.post(() -> Toast.makeText(this,
                                    "状态添加失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void saveItem(Dialog dialog, JSONObject item, String name, String priceText,
                          String category, String note, String statusId, boolean privateItem) {
        if (selectedImage == null && (item == null || item.optString("image").isEmpty())) {
            Toast.makeText(this, "先选一张照片", Toast.LENGTH_SHORT).show();
            return;
        }

        dialog.dismiss();
        new Thread(() -> {
            try {
                String image = item == null ? "" : item.optString("image", "");
                if (selectedImage != null) {
                    image = uploadImage(selectedImage);
                }

                JSONObject body = new JSONObject();
                body.put("type", currentType);
                body.put("name", name);
                body.put("price", parseDouble(priceText));
                body.put("category", category);
                body.put("note", note);
                body.put("statusId", statusId);
                body.put("private", privateItem);
                body.put("image", image);
                if (item != null) body.put("id", item.optInt("id", 0));

                request("POST", "/api/collections", body);
                main.post(() -> {
                    load();
                    Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private String uploadImage(Uri uri) throws Exception {
        Bitmap bitmap;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(input);
        }
        if (bitmap == null) throw new Exception("图片读不出来");

        int max = 1400;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scale = Math.min(1f, max / (float) Math.max(width, height));
        if (scale < 1f) {
            bitmap = Bitmap.createScaledBitmap(bitmap,
                    Math.round(width * scale), Math.round(height * scale), true);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out);
        JSONObject body = new JSONObject();
        body.put("data", Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP));
        String raw = request("POST", "/api/collections/upload", body);
        JSONObject data = new JSONObject(afterNewline(raw));
        return data.optString("url", "");
    }

    private void deleteItem(int id) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                request("POST", "/api/collections/delete", body);
                main.post(this::load);
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "删除失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void loadImage(String url, ImageView view) {
        if (url == null || url.isEmpty()) return;
        Bitmap cached = imageCache.get(url);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        new Thread(() -> {
            try {
                String base = server();
                Bitmap bitmap = BitmapFactory.decodeStream(
                        new URL(base + url).openStream());
                if (bitmap == null) return;
                imageCache.put(url, bitmap);
                main.post(() -> view.setImageBitmap(bitmap));
            } catch (Exception ignored) {
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_IMAGE && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            selectedImage = data.getData();
            editorImage.setImageURI(selectedImage);
        }
    }

    private JSONObject findStatus(String id) {
        for (JSONObject status : statuses) {
            if (id.equals(status.optString("id"))) return status;
        }
        return null;
    }

    private String statusName(String id) {
        JSONObject status = findStatus(id);
        return status == null ? "已拥有" : status.optString("name", "已拥有");
    }

    private int indexOf(String type) {
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equals(type)) return i;
        }
        return 0;
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private String server() { return Config.BASE; }

    private String request(String method, String path, JSONObject body) throws Exception {
        HttpURLConnection conn = (HttpURLConnection)
                new URL(server() + path).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(30000);
        String token = Config.OWNER_TOKEN;
        conn.setRequestProperty("Authorization", "Bearer " + token);

        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = conn.getResponseCode();
        InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        StringBuilder text = new StringBuilder();
        if (stream != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) text.append(line);
            }
        }
        return "HTTP " + code + "\n" + text;
    }

    private String afterNewline(String value) {
        if (value == null) return "";
        int index = value.indexOf('\n');
        return index >= 0 ? value.substring(index + 1) : value;
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
