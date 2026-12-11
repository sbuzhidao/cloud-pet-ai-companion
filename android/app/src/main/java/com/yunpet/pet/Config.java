package com.yunpet.pet;

public final class Config {

    public static final String BASE = BuildConfig.BASE;
    public static final boolean IS_TEST = "dev".equals(BuildConfig.FLAVOR);
    public static final String OWNER_TOKEN =
            "<REDACTED_TOKEN>";

    private Config() {
    }
}
