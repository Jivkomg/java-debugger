package com.debugdemo.traps;

import java.util.HashMap;
import java.util.Map;

/**
 * DEMO: Autoboxing NullPointerException
 *
 * When you unbox a null Integer to int, Java throws NullPointerException.
 * The stack trace points at the assignment line, which looks perfectly normal.
 *
 * This is especially nasty with Map.get() — if the key is absent, get() returns
 * null, and auto-unboxing to a primitive throws NPE.
 *
 * Java 14+ Helpful NPEs make this easier: the message now says
 * "Cannot invoke Integer.intValue() because the return value of Map.get() is null"
 *
 * Run with: java -XX:+ShowCodeDetailsInExceptionMessages (default on since Java 15)
 */
public class AutoboxingNpeDemo {

    public static void main(String[] args) {
        Map<String, Integer> inventory = new HashMap<>();
        inventory.put("widgets", 100);
        inventory.put("gadgets", 50);

        System.out.println("Widgets in stock: " + getStock(inventory, "widgets"));
        System.out.println("Gadgets in stock: " + getStock(inventory, "gadgets"));

        try {
            System.out.println("Gizmos in stock: " + getStock(inventory, "gizmos"));
        } catch (NullPointerException e) {
            System.out.println("CAUGHT NPE: " + e.getMessage());
            System.out.println("  This is the autoboxing trap — Map.get() returned null,");
            System.out.println("  then Java tried to unbox null Integer to int.");
        }

        System.out.println();
        System.out.println("FIX: " + getStockSafe(inventory, "gizmos"));
    }

    static int getStock(Map<String, Integer> inventory, String item) {
        int count = inventory.get(item);  // NPE when key is absent
        return count;
    }

    static int getStockSafe(Map<String, Integer> inventory, String item) {
        return inventory.getOrDefault(item, 0);
    }
}
