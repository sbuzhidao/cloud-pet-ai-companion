package com.yunpet.pet;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

public class PetApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        final SharedPreferences prefs = getSharedPreferences("pet", MODE_PRIVATE);
        final Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            StringBuilder trace = new StringBuilder();
            trace.append(throwable.toString()).append("\n");
            for (StackTraceElement element : throwable.getStackTrace()) {
                trace.append("  at ").append(element).append("\n");
            }
            prefs.edit().putString("lastCrash", trace.toString()).apply();
            Log.e("PetCrash", "app uncaught", throwable);
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }
}
