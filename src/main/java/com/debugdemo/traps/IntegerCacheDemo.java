package com.debugdemo.traps;

/**
 * DEMO: Integer == Integer — Reference Comparison Trap
 *
 * Java caches Integer objects for values -128 to 127.
 * Using == on Integer objects compares references, not values.
 * This works "by accident" for small values and fails silently for larger ones.
 *
 * The audience should predict the output before you run it.
 */
public class IntegerCacheDemo {

    public static void main(String[] args) {
        Integer a = 127;
        Integer b = 127;
        System.out.println("127 == 127 ? " + (a == b));       // true (cached)

        Integer c = 128;
        Integer d = 128;
        System.out.println("128 == 128 ? " + (c == d));       // false (not cached!)

        Integer e = -128;
        Integer f = -128;
        System.out.println("-128 == -128 ? " + (e == f));     // true (cached)

        Integer g = -129;
        Integer h = -129;
        System.out.println("-129 == -129 ? " + (g == h));     // false (not cached!)

        System.out.println();
        System.out.println("FIX: always use .equals() for object comparison");
        System.out.println("128.equals(128) ? " + c.equals(d));  // true
    }

    /**
     * This method has a subtle bug that only manifests when quantity > 127.
     * Perfect for a "find the bug" audience exercise.
     */
    public static boolean isQuantityMatch(Integer expected, Integer actual) {
        return expected == actual;  // BUG: should be .equals()
    }
}
