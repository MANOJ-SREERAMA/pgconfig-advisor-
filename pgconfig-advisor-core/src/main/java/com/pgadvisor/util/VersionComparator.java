package com.pgadvisor.util;

import java.util.Comparator;

public class VersionComparator implements Comparator<String> {
    @Override
    public int compare(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        int length = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < length; i++) {
            int l = i < leftParts.length ? Integer.parseInt(leftParts[i]) : 0;
            int r = i < rightParts.length ? Integer.parseInt(rightParts[i]) : 0;
            if (l != r) {
                return Integer.compare(l, r);
            }
        }
        return 0;
    }

    public boolean isAtLeast(String actual, String minimum) {
        return compare(actual, minimum) >= 0;
    }
}
