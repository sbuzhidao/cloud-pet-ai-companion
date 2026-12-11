package com.yunpet.pet;

import java.util.ArrayList;
import java.util.List;

public class DressupAssets {
    public static final String[] THEMES = {"cream", "retro", "moon", "castle"};
    public static final String[] THEME_NAMES = {"奶油软萌", "复古浪漫", "清冷月白", "城堡风"};
    public static final String[] EXTRA_IDS = {
            "star_clip", "whale_hat", "cloud_dress", "book_dress",
            "moon_shoes", "whale_boots", "book_bag", "cute_trident",
            "frostsea_head", "frostsea_dress", "frostsea_shoes", "frostsea_acc",
            "blackberry_head", "blackberry_dress", "blackberry_shoes", "blackberry_acc",
            "forest_head", "forest_dress", "forest_shoes", "forest_acc",
            "jelly_head", "jelly_dress", "jelly_shoes", "jelly_acc"
    };
    public static final String[] EXTRA_NAMES = {
            "星轨侧夹", "鲸鱼帽子", "云朵背带裙", "旧书页背心裙",
            "月光玛丽珍", "鲸尾短靴", "怀表书袋", "可爱三叉戟",
            "霜蓝贝壳发冠", "海玻璃短裙", "贝壳玛丽珍", "海螺挂饰",
            "黑莓贝雷帽", "酒红提花长裙", "焦糖短靴", "蝙蝠法杖",
            "软萌小鹿角发冠", "苔光森林短裙", "木纹雕花短靴", "原木萤火提灯",
            "琉璃水母发冠", "极光水母连衣短裙", "果冻低跟水母鞋", "软萌水母腰挂"
    };
    public static final int[] EXTRA_SLOTS = {
            0, 0, 1, 1, 2, 2, 3, 3,
            0, 1, 2, 3,
            0, 1, 2, 3,
            0, 1, 2, 3,
            0, 1, 2, 3
    };

    public static void setRemote(List<RemoteAssets.Item> remote) {
        // Remote registry is read directly by keysForSlot.
    }

    public static List<String> keysForSlot(int slot) {
        List<String> keys = new ArrayList<>();
        for (String theme : THEMES) keys.add(theme);
        for (int i = 0; i < EXTRA_IDS.length; i++) {
            if (EXTRA_SLOTS[i] == slot) keys.add("extra:" + EXTRA_IDS[i]);
        }
        for (RemoteAssets.Item item : RemoteAssets.items()) {
            if (item.slot != slot) continue;
            boolean bundled = false;
            for (String id : EXTRA_IDS) if (id.equals(item.id)) bundled = true;
            if (!bundled) keys.add("remote:" + item.id);
        }
        return keys;
    }

    public static String path(String key, int slot) {
        if (key != null && key.startsWith("remote:")) {
            RemoteAssets.Item item = RemoteAssets.find(key.substring(7));
            return item == null ? "" : item.file.getAbsolutePath();
        }
        if (key != null && key.startsWith("extra:")) {
            return "dressup/extras/" + key.substring(6) + ".jpg";
        }
        return "dressup/styles/" + key + "/" + slotName(slot) + ".jpg";
    }

    public static String name(String key) {
        if (key != null && key.startsWith("remote:")) {
            RemoteAssets.Item item = RemoteAssets.find(key.substring(7));
            return item == null ? key : item.name;
        }
        if (key != null && key.startsWith("extra:")) {
            String id = key.substring(6);
            for (int i = 0; i < EXTRA_IDS.length; i++) {
                if (EXTRA_IDS[i].equals(id)) return EXTRA_NAMES[i];
            }
            return id;
        }
        for (int i = 0; i < THEMES.length; i++) {
            if (THEMES[i].equals(key)) return THEME_NAMES[i];
        }
        return key == null ? "" : key;
    }

    public static String themeName(String key) {
        if (key != null && key.startsWith("remote:")) {
            RemoteAssets.Item item = RemoteAssets.find(key.substring(7));
            return item == null ? key : item.setName;
        }
        for (int i = 0; i < THEMES.length; i++) {
            if (THEMES[i].equals(key)) return THEME_NAMES[i];
        }
        return key == null ? "" : key;
    }

    private static String slotName(int slot) {
        String[] slots = {"head", "dress", "shoes", "acc"};
        return slot >= 0 && slot < slots.length ? slots[slot] : "head";
    }
}
