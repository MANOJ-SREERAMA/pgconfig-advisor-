package com.pgadvisor.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VersionComparatorTest {
    private final VersionComparator comparator = new VersionComparator();

    @Test
    void comparesMajorVersions() {
        assertTrue(comparator.compare("15", "14") > 0);
    }

    @Test
    void comparesMinorVersions() {
        assertTrue(comparator.compare("15.2", "15.1") > 0);
    }

    @Test
    void detectsMinimumVersion() {
        assertTrue(comparator.isAtLeast("15", "9.6"));
    }
}
