package com.debugdemo.advanced;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * DEMO: Custom Renderers — Better Data Visualization in the Debugger
 *
 * By default, the Variables panel shows objects using toString(). But toString()
 * has problems:
 *   - It runs in PRODUCTION too — may log sensitive data (passwords, tokens)
 *   - May trigger expensive operations (DB queries, lazy loading)
 *   - Shows too much or too little information for debugging
 *
 * Custom Renderers only run inside the IDE, never in production.
 *
 * === Setting up a Custom Renderer in IntelliJ ===
 *
 * 1. Go to: Settings → Build → Debugger → Data Views → Java Type Renderers
 * 2. Click "+" to add a new renderer
 * 3. Set the fully qualified class name (e.g., com.debugdemo.advanced.CustomRendererDemo$Session)
 * 4. In "When rendering a node" → "Use expression":
 *       "Session[" + userId + "] " + (active ? "ACTIVE" : "EXPIRED") + " since " + new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date(createdAt))
 * 5. In "When expanding a node" → "Use default" or define children
 *
 * === Expression-based Renderer Examples ===
 *
 * For Session:
 *   "Session[" + userId + "] " + (active ? "ACTIVE" : "EXPIRED")
 *
 * For ApiResponse:
 *   statusCode + " " + (success ? "OK" : "FAIL") + " — " + (body != null ? body.substring(0, Math.min(body.length(), 50)) : "null")
 *
 * For matrix (int[][]):
 *   Arrays.length + "x" + (Arrays.length > 0 ? Arrays[0].length : 0) + " matrix"
 *
 * === Annotation-based Renderers ===
 *
 * Using @org.jetbrains.annotations.Debug.Renderer on your class:
 *   @Debug.Renderer(text = "\"Session[\" + userId + \"] \" + (active ? \"ACTIVE\" : \"EXPIRED\")")
 *
 * This standardizes rendering for the WHOLE team — committed to version control.
 * Much safer than toString() because it only runs in the debugger.
 */
public class CustomRendererDemo {

    /**
     * Configure a renderer for this class:
     *   text = "Session[" + userId + "] " + (active ? "ACTIVE" : "EXPIRED")
     *   childrenArray = permissions.toArray()
     */
    @org.jetbrains.annotations.Debug.Renderer(
            text = "\"Session[\" + userId + \"] \" + (active ? \"ACTIVE\" : \"EXPIRED\") + \" perms=\" + permissions.size()",
            childrenArray = "permissions.toArray()",
            hasChildren = "!permissions.isEmpty()"
    )
    static class Session {
        final String userId;
        final long createdAt;
        boolean active;
        final List<String> permissions;
        final String authToken;  // Sensitive! Should NOT appear in toString()

        Session(String userId, List<String> permissions, String authToken) {
            this.userId = userId;
            this.createdAt = System.currentTimeMillis();
            this.active = true;
            this.permissions = permissions;
            this.authToken = authToken;
        }

        // Intentionally NO toString() — renderers are safer
    }

    /**
     * Configure a renderer for this class:
     *   text = statusCode + " " + (success ? "OK" : "FAIL") + " — " + body.substring(0, Math.min(50, body.length()))
     */
    @org.jetbrains.annotations.Debug.Renderer(
            text = "statusCode + \" \" + (success ? \"OK\" : \"FAIL\") + \" — \" + (body != null ? body.substring(0, Math.min(50, body.length())) : \"null\")"
    )
    static class ApiResponse {
        final int statusCode;
        final boolean success;
        final String body;
        final long latencyMs;

        ApiResponse(int statusCode, boolean success, String body, long latencyMs) {
            this.statusCode = statusCode;
            this.success = success;
            this.body = body;
            this.latencyMs = latencyMs;
        }
    }

    public static void main(String[] args) {
        List<Session> sessions = createSessions();
        List<ApiResponse> responses = simulateApiCalls();

        // BREAKPOINT HERE — look at sessions and responses in the Variables panel.
        // Without custom renderers: you see Session@4a574795, ApiResponse@7c30a502
        // With renderers: you see "Session[alice] ACTIVE perms=3", "200 OK — {\"data\":..."
        System.out.println("Sessions: " + sessions.size());
        System.out.println("API calls: " + responses.size());

        sessions.get(2).active = false;  // Expire one session

        // BREAKPOINT HERE — notice session[2] now shows "EXPIRED"
        System.out.println("After expiry:");
        for (Session s : sessions) {
            System.out.printf("  %s: %s (%d perms)%n",
                    s.userId, s.active ? "active" : "expired", s.permissions.size());
        }
    }

    private static List<Session> createSessions() {
        List<Session> sessions = new ArrayList<>();
        sessions.add(new Session("alice",
                List.of("read", "write", "admin"),
                "eyJhbGciOiJIUzI1NiJ9.secret-token-alice"));
        sessions.add(new Session("bob",
                List.of("read"),
                "eyJhbGciOiJIUzI1NiJ9.secret-token-bob"));
        sessions.add(new Session("carol",
                List.of("read", "write"),
                "eyJhbGciOiJIUzI1NiJ9.secret-token-carol"));
        return sessions;
    }

    private static List<ApiResponse> simulateApiCalls() {
        return List.of(
                new ApiResponse(200, true, "{\"data\": [{\"id\": 1, \"name\": \"Widget\"}, {\"id\": 2, \"name\": \"Gadget\"}]}", 45),
                new ApiResponse(201, true, "{\"created\": true, \"id\": 42}", 120),
                new ApiResponse(404, false, "{\"error\": \"Resource not found\", \"path\": \"/api/v2/users/999\"}", 12),
                new ApiResponse(500, false, "{\"error\": \"Internal server error\", \"trace\": \"NullPointerException at...\"}", 5000),
                new ApiResponse(200, true, "{\"items\": [], \"total\": 0, \"page\": 1}", 30)
        );
    }
}
