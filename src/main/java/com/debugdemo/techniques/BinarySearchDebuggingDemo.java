package com.debugdemo.techniques;

import java.util.List;

/**
 * DEMO: Binary Search Debugging
 *
 * A long call chain processes data through 8 stages. The bug is in ONE stage.
 * Instead of stepping through all 8, place a breakpoint at stage 4 (the midpoint).
 * Inspect: is the data correct at that point?
 *   - YES → bug is in stages 5–8. Breakpoint at stage 6.
 *   - NO  → bug is in stages 1–4. Breakpoint at stage 2.
 * Repeat. Find the bug in 3 stops instead of 8.
 *
 * This is the same principle as binary search: O(log n) instead of O(n).
 */
public class BinarySearchDebuggingDemo {

    public static void main(String[] args) {
        String input = "Hello World 123";

        String result = pipeline(input);

        System.out.println("Input:    \"" + input + "\"");
        System.out.println("Expected: \"HELLO_WORLD_123_PROCESSED_VALIDATED_ENCODED_FINAL\"");
        System.out.println("Actual:   \"" + result + "\"");
        System.out.println("Match:    " + "HELLO_WORLD_123_PROCESSED_VALIDATED_ENCODED_FINAL".equals(result));
    }

    static String pipeline(String input) {
        String s1 = stage1_normalize(input);
        String s2 = stage2_trim(s1);
        String s3 = stage3_uppercase(s2);
        String s4 = stage4_replaceSpaces(s3);      // <-- Start here (midpoint)
        String s5 = stage5_appendSuffix(s4);
        String s6 = stage6_validate(s5);            // <-- BUG IS HERE
        String s7 = stage7_encode(s6);
        String s8 = stage8_finalize(s7);
        return s8;
    }

    private static String stage1_normalize(String s)    { return s.strip(); }
    private static String stage2_trim(String s)         { return s.trim(); }
    private static String stage3_uppercase(String s)    { return s.toUpperCase(); }
    private static String stage4_replaceSpaces(String s){ return s.replace(' ', '_'); }
    private static String stage5_appendSuffix(String s) { return s + "_PROCESSED"; }
    private static String stage6_validate(String s)     { return s.replace("_", "-") + "_VALIDATED"; } // BUG: replaces underscores
    private static String stage7_encode(String s)       { return s + "_ENCODED"; }
    private static String stage8_finalize(String s)     { return s + "_FINAL"; }
}
