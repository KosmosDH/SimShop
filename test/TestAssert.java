package test;

import java.util.Objects;

public final class TestAssert {
    private static int passed = 0;

    private TestAssert() {}

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Ожидалось: <" + expected + ">, получено: <" + actual + ">");
        }
        passed++;
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    public static void assertTrue(boolean condition) {
        assertTrue(condition, "Ожидалось true, но получено false");
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    public static void assertFalse(boolean condition) {
        assertFalse(condition, "Ожидалось false, но получено true");
    }

    public static void assertNull(Object actual) {
        if (actual != null) {
            throw new AssertionError("Ожидалось null, получено: <" + actual + ">");
        }
        passed++;
    }

    public static void assertNotNull(Object actual) {
        if (actual == null) {
            throw new AssertionError("Ожидалось не-null значение, но получено null");
        }
        passed++;
    }

    public static <T extends Throwable> void assertThrows(Class<T> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                passed++;
                return;
            }
            throw new AssertionError("Ожидалось исключение " + expectedType.getSimpleName()
                    + ", но выброшено " + ex.getClass().getSimpleName(), ex);
        }
        throw new AssertionError("Ожидалось исключение " + expectedType.getSimpleName() + ", но оно не было выброшено");
    }

    public static int passedCount() {
        return passed;
    }
}
