package ead.leavebooking.common;

/** Assertion helpers for invariants & arguments. */
public abstract class AssertionConcern {

    protected void fail(String message) {
        throw new IllegalArgumentException(message);
    }

    protected void assertArgumentNotNull(Object value, String message) {
        if (value == null) fail(message);
    }

    protected void assertArgumentNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) fail(message);
    }

    protected void assertArgumentTrue(boolean condition, String message) {
        if (!condition) fail(message);
    }

    protected void assertStateTrue(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    protected void assertRangeInclusive(int value, int min, int max, String message) {
        if (value < min || value > max) fail(message);
    }
}
