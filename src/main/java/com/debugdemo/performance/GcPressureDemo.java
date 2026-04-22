package com.debugdemo.performance;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: GC Pressure — Correlating GC Pauses with Slowdowns
 *
 * This program creates excessive short-lived objects, forcing frequent GC.
 * Run with GC logging to see the correlation between pauses and throughput drops.
 *
 * Run with:
 *   Java 9+:  -Xlog:gc*:file=gc.log:time,uptime,level,tags
 *   Java 8:   -verbose:gc -XX:+PrintGCDetails -XX:+PrintGCDateStamps -Xloggc:gc.log
 *
 * Also try different collectors:
 *   -XX:+UseG1GC           (default in modern JDKs)
 *   -XX:+UseZGC            (low-latency, Java 15+)
 *   -XX:+UseShenandoahGC   (low-latency, OpenJDK)
 *
 * Compare gc.log output between collectors to see pause time differences.
 */
public class GcPressureDemo {

    public static void main(String[] args) {
        System.out.println("GC Pressure Demo — run with -Xlog:gc*:file=gc.log");
        System.out.println("Watch GC pauses correlate with processing slowdowns\n");

        for (int round = 0; round < 10; round++) {
            long start = System.nanoTime();
            createGarbage(500_000);
            long elapsed = (System.nanoTime() - start) / 1_000_000;

            System.out.printf("[%s] Round %d: %d ms%n",
                    LocalDateTime.now(), round, elapsed);
        }
    }

    private static void createGarbage(int count) {
        List<String> temp = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            temp.add("Object-" + i + "-" + System.nanoTime());
        }
        // temp goes out of scope → all those strings become garbage
    }
}
