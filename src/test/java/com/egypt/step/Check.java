package com.egypt.step;

/**
 * Package-private Cucumber-only assertion helper (no TestNG Assert dependency).
 * Throws AssertionError directly so Cucumber reports standard failed steps cleanly.
 */
final class Check {

    private Check() {
    }

    static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void isFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    static void equalsObj(Object actual, Object expected, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " [expected=<" + expected + ">, actual=<" + actual + ">]");
        }
    }

    static void notEqualsObj(Object actual, Object unexpected, String message) {
        if (unexpected == null ? actual == null : unexpected.equals(actual)) {
            throw new AssertionError(message + " [unexpected value=<" + actual + ">]");
        }
    }

    static void notNull(Object value, String message) {
        if (value == null) {
            throw new AssertionError(message);
        }
    }
}
