package com.pgadvisor.util;

public final class FormatUtils {
    private FormatUtils() {
    }

    public static String mb(int value) {
        return value + "MB";
    }

    public static String bool(boolean value) {
        return value ? "on" : "off";
    }

    public static String quoteIfNeeded(String value) {
        if (value == null) {
            return "''";
        }
        return value.matches("[A-Za-z0-9_.,-]+") ? value : "'" + value.replace("'", "''") + "'";
    }

    public static String envName(String parameter) {
        return parameter.toUpperCase().replace('.', '_');
    }
}
