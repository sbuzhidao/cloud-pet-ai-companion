package com.yunpet.keeper;

import android.content.Context;

public final class KeeperServer {
    public static String base(Context context) {
        if ("prod".equals(BuildConfig.FLAVOR)) return BuildConfig.BASE;
        return context.getSharedPreferences("keeper", Context.MODE_PRIVATE)
                .getString("server", BuildConfig.BASE);
    }

    private KeeperServer() {
    }
}
