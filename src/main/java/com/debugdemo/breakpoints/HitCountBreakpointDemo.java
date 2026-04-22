package com.debugdemo.breakpoints;

import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: Hit Count Breakpoints
 *
 * Problem: a loop processes 500 records. The bug manifests on iteration 347.
 * Stepping through 346 iterations manually is not an option.
 *
 * Fix: set a breakpoint inside the loop, right-click it, set Pass Count = 347.
 * The debugger skips the first 346 iterations and pauses exactly where
 * the bug occurs.
 *
 * Combine with conditional breakpoints for even more precision.
 */
public class HitCountBreakpointDemo {

    public static void main(String[] args) {
        List<String> records = generateRecords(500);
        List<String> processed = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {
            String result = transform(records.get(i), i); // <-- Set hit count breakpoint: 347
            processed.add(result);
        }

        long errorCount = processed.stream().filter(r -> r.startsWith("ERROR")).count();
        System.out.println("Processed: " + processed.size() + ", Errors: " + errorCount);
    }

    private static String transform(String record, int index) {
        if (index == 346) {
            return "ERROR: corrupt data at index " + index;
        }
        return "OK: " + record.toUpperCase();
    }

    private static List<String> generateRecords(int count) {
        List<String> records = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            records.add("record-" + i);
        }
        return records;
    }
}
