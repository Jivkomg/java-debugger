package com.debugdemo.traps;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * DEMO: ConcurrentModificationException — NOT a threading bug
 *
 * Despite the name, this exception is usually thrown from single-threaded code.
 * It happens when you structurally modify a collection while iterating over it.
 *
 * Common mistake: removing elements from a list inside a for-each loop.
 */
public class ConcurrentModificationDemo {

    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of(
                "Alice", "Bob", "Charlie", "David", "Eve", "Frank"
        ));

        System.out.println("=== The Bug ===");
        try {
            removeShortNamesBuggy(new ArrayList<>(names));
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("ConcurrentModificationException! (single-threaded!)");
        }

        System.out.println("\n=== Fix 1: Iterator.remove() ===");
        List<String> list1 = new ArrayList<>(names);
        removeWithIterator(list1);
        System.out.println("Result: " + list1);

        System.out.println("\n=== Fix 2: removeIf() ===");
        List<String> list2 = new ArrayList<>(names);
        list2.removeIf(name -> name.length() <= 3);
        System.out.println("Result: " + list2);

        System.out.println("\n=== Fix 3: Stream + filter (new list) ===");
        List<String> list3 = names.stream()
                .filter(name -> name.length() > 3)
                .toList();
        System.out.println("Result: " + list3);

        System.out.println("\n=== Fix 4: CopyOnWriteArrayList (thread-safe) ===");
        List<String> list4 = new CopyOnWriteArrayList<>(names);
        for (String name : list4) {
            if (name.length() <= 3) list4.remove(name);
        }
        System.out.println("Result: " + list4);
    }

    private static void removeShortNamesBuggy(List<String> names) {
        for (String name : names) {
            if (name.length() <= 3) {
                names.remove(name);  // BUG: structural modification during iteration
            }
        }
    }

    private static void removeWithIterator(List<String> names) {
        Iterator<String> it = names.iterator();
        while (it.hasNext()) {
            if (it.next().length() <= 3) {
                it.remove();
            }
        }
    }
}
