package com.debugdemo.performance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DEMO: Memory Leak — Heap Dump Analysis
 *
 * This simulates a common memory leak: a cache that grows without bound
 * because entries are never evicted.
 *
 * Run with:
 *   java -Xmx64m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=./heap.hprof
 *        com.debugdemo.performance.MemoryLeakDemo
 *
 * When it OOMs:
 * 1. A heap dump is automatically written to heap.hprof
 * 2. Open in Eclipse MAT or VisualVM
 * 3. Look at "Leak Suspects" → it points to the unbounded cache map
 * 4. Check "Retained Size" to see how much memory each object holds
 *
 * Manual heap dump while running:
 *   jcmd <pid> GC.heap_dump /tmp/heap.hprof
 */
public class MemoryLeakDemo {

    private static final Map<String, List<byte[]>> cache = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Memory Leak Demo — watch memory grow");
        System.out.println("Run with: -Xmx64m -XX:+HeapDumpOnOutOfMemoryError");
        System.out.println();

        int iteration = 0;
        try {
            while (true) {
                String key = "session-" + iteration;
                List<byte[]> data = new ArrayList<>();
                data.add(new byte[1024 * 10]); // 10 KB per entry
                cache.put(key, data);

                if (iteration % 100 == 0) {
                    long usedMB = (Runtime.getRuntime().totalMemory()
                            - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                    System.out.printf("Iteration %d, cache size: %d, used memory: %d MB%n",
                            iteration, cache.size(), usedMB);
                }
                iteration++;
            }
        } catch (OutOfMemoryError e) {
            System.out.println("\nOOM after " + iteration + " iterations");
            System.out.println("Cache had " + cache.size() + " entries — unbounded growth!");
            System.out.println("Check heap.hprof for analysis");
        }
    }
}
