package com.debugdemo.breakpoints;

import java.util.HashMap;
import java.util.Map;

/**
 * DEMO: Exception Breakpoints
 *
 * The bug: a NullPointerException is thrown somewhere deep in the call chain
 * but is caught and silently swallowed. The program produces wrong results
 * with no visible error.
 *
 * Fix: set an Exception Breakpoint on NullPointerException (break on THROW,
 * not on CATCH). The debugger pauses at the exact throw site, revealing
 * the root cause instantly.
 *
 * In IntelliJ: Run > View Breakpoints > + > Java Exception Breakpoint > NullPointerException
 */
public class ExceptionBreakpointDemo {

    private static final Map<String, Map<String, String>> configStore = new HashMap<>();

    public static void main(String[] args) {
        initConfig();

        String dbHost = getConfigValue("database", "host");
        String dbPort = getConfigValue("database", "port");
        String cacheHost = getConfigValue("cache", "host");
        String cacheTimeout = getConfigValue("cache", "timeout");

        System.out.println("DB:    " + dbHost + ":" + dbPort);
        System.out.println("Cache: " + cacheHost + " (timeout=" + cacheTimeout + ")");
    }

    private static String getConfigValue(String section, String key) {
        try {
            return configStore.get(section).get(key);
        } catch (NullPointerException e) {
            return "DEFAULT";
        }
    }

    private static void initConfig() {
        Map<String, String> db = new HashMap<>();
        db.put("host", "localhost");
        db.put("port", "5432");
        configStore.put("database", db);
        // "cache" section is missing — getConfigValue("cache", ...) will NPE
    }
}
