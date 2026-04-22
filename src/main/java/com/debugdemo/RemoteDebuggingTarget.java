package com.debugdemo;

import com.debugdemo.model.Order;
import com.debugdemo.model.OrderProcessor;

import java.math.BigDecimal;
import java.util.Random;

/**
 * DEMO: Remote Debugging Target
 *
 * Start this application with remote debugging enabled:
 *
 *   java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 \
 *        -cp target/classes com.debugdemo.RemoteDebuggingTarget
 *
 * Then attach your IDE:
 *   IntelliJ: Run > Edit Configurations > + > Remote JVM Debug > port 5005
 *   VS Code:  Add a "Java: Attach" launch config with port 5005
 *
 * For Docker:
 *   docker run -p 5005:5005 -e JAVA_TOOL_OPTIONS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005" myapp
 *
 * Key flags:
 *   server=y       → JVM listens for debugger connections
 *   suspend=n      → don't wait for debugger to attach (use suspend=y for startup bugs)
 *   address=*:5005 → listen on all interfaces, port 5005
 */
public class RemoteDebuggingTarget {

    public static void main(String[] args) {
        System.out.println("Starting");
        for (char c = 'A'; c < 'Z'; c++) {
            try {
                Thread.sleep(2500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println(c);
        }
        System.out.println("Complete");
    }
}
