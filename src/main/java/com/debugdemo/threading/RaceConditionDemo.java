package com.debugdemo.threading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DEMO: Race Condition
 * The addIfAbsent method checks if a list contains a specific element,
 * and if not, adds it. We call this method twice from different threads.
 * Both times we pass the same integer value (17), and because of the guard condition 
 * (!a.contains(x)), only the first thread to call that method should be able to add the value.
 * The use of SynchronizedList is supposed to protect us against race conditions. 
 * Finally, the System.out.println(a) statement prints out the contents of the list.
 * If we were to use this code for a long time, we would see that at times it still 
 * produces unexpected results.
 *
 * Debugging approach:
 * 1. Set a breakpoint inside a.add(x)()
 * 2. In breakpoint settings, set "Suspend" to "Thread" (not "All")
 * 3. This lets you observe one thread while others continue
 *
 * Then show the fix: synchronized
 */
public class RaceConditionDemo {
    static final List a = Collections.synchronizedList(new ArrayList());

    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> addIfAbsent(17));
        t.start();
        addIfAbsent(17);
        t.join();
        System.out.println(a);
    }

    private static void addIfAbsent(int x) {
        if (!a.contains(x)) {
            a.add(x);
        }
    }
}
