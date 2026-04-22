# The Art of Debugging — Java Demo Project

Companion project for the **"The Art of Debugging — Java-Focused"** presentation (45 min).  
Every package maps to a section of the talk. Each class is self-contained and runnable.

## Prerequisites

- **Java 17+** (for helpful NPEs, records, text blocks)
- **Maven 3.8+**
- **IDE**: IntelliJ IDEA or VS Code with Java extensions

```bash
mvn compile        # compile everything
mvn test           # run the test suite (1 test intentionally fails — see section 4)
```

> **Note**: One test (`BinarySearchDebuggingTest.pipelineShouldPreserveUnderscores`) is
> **designed to fail**. It captures the bug in the pipeline — this is the "write a failing
> test first" demo for section 4. Fix the bug in `stage6_validate()` and watch it go green.

---

## Presentation → Demo Mapping

### 1. Print Statements — The Trap (~4 min)

| Demo | What it shows |
|------|---------------|
| `PrintVsLoggingDemo` | Side-by-side: raw `println` vs SLF4J + MDC structured logging |

**Live demo**: Run it, compare the two outputs. Point out: no timestamp, no thread, no severity in the println version.

---

### 2. Java Debugger — The Real Toolbox (~12 min)

#### Breakpoint Types

| Demo | What it shows | Audience action |
|------|---------------|-----------------|
| `breakpoints.ConditionalBreakpointDemo` | 1000 orders, only a few are high-value | Set breakpoint with condition `order.getTotal() > 10000` |
| `breakpoints.ExceptionBreakpointDemo` | Silent NPE caught and swallowed | Set Exception Breakpoint on `NullPointerException` (throw, not catch) |
| `breakpoints.MethodBreakpointDemo` | `getTotal()` called from 3 places | Set Method Breakpoint on `Order.getTotal()` — diamond icon in gutter |
| `breakpoints.HitCountBreakpointDemo` | Bug on iteration 347 of 500 | Set hit count = 347 to skip straight to the bug |
| `breakpoints.LoggingBreakpointDemo` | Trace execution without touching code | Uncheck "Suspend", enable "Evaluate and log" |

#### Stepping, Evaluate, Hot Code Replace

| Demo | What it shows |
|------|---------------|
| `stepping.StepMechanicsDemo` | Step Over / Into / Out / Run to Cursor / Drop Frame |
| `evaluate.EvaluateExpressionDemo` | Alt+F8: run expressions, call methods, mutate state at a breakpoint |
| `hotswap.HotCodeReplaceDemo` | Fix a bug mid-session: change `10` to `100`, JVM reloads the method |

#### Remote & Multi-threaded Debugging

| Demo | What it shows |
|------|---------------|
| `RemoteDebuggingTarget` | Start with `-agentlib:jdwp=...`, attach from IDE |
| `threading.RaceConditionDemo` | Shared counter, lost increments — suspend per-thread |
| `threading.DeadlockDemo` | ABBA deadlock, detect with `jstack <pid>` |
| `threading.ThreadDebuggingDemo` | Freeze/resume threads, inspect stacks independently |

**Remote debugging command:**
```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 \
     -cp target/classes com.debugdemo.RemoteDebuggingTarget
```

**Deadlock detection:**
```bash
jps                    # find PID
jstack <pid>           # look for "Found one Java-level deadlock"
```

---

### 3. Concrete Techniques (~8 min)

| Demo | What it shows |
|------|---------------|
| `techniques.BinarySearchDebuggingDemo` | 8-stage pipeline, bug in stage 6. Breakpoint at midpoint, bisect. |
| `techniques.StackTraceReadingDemo` | 3 examples: deep NPE, chained exception, misleading message |
| `techniques.MinimalReproDemo` | Complex system → stripped to `0.1 + 0.2 != 0.3` |

#### Java-Specific Traps

| Demo | The trap |
|------|----------|
| `traps.IntegerCacheDemo` | `Integer == Integer` is reference comparison; fails outside -128..127 |
| `traps.AutoboxingNpeDemo` | `int x = map.get("missing")` → NPE from autoboxing null |
| `traps.ConcurrentModificationDemo` | Removing from a list during for-each — NOT a threading bug |
| `traps.SilentOverflowDemo` | `1_000_000 * 1_000_000` overflows silently — no exception |
| `traps.StringEqualsDemo` | `==` works on interned literals, fails on runtime strings |

**JVM diagnostic flags to show:**
```bash
# Heap dump on OOM
-XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp/heap.hprof

# GC logging (Java 9+)
-Xlog:gc*:file=gc.log:time,uptime,level,tags

# Thread dump
jstack <pid>
```

---

### 4. Lock the Bug With a Test (~4 min)

| Test class | What it demonstrates |
|------------|---------------------|
| `traps.IntegerCacheTrapTest` | `@ParameterizedTest` + `@MethodSource` for boundary conditions |
| `traps.AutoboxingNpeTrapTest` | `assertThatThrownBy` — capturing exception behavior |
| `techniques.BinarySearchDebuggingTest` | Failing test that proves the pipeline bug exists |
| `workflow.BugFixWorkflowTest` | Full workflow: failing test → fix → green. `@CsvSource` boundaries |

**Run tests:**
```bash
mvn test
```

**Mutation testing with PIT:**
```bash
mvn org.pitest:pitest-maven:mutationCoverage
# Report: target/pit-reports/index.html
```

---

### 5. Beyond Bugs — Performance & Memory (~6 min)

| Demo | What it shows | Tool to use |
|------|---------------|-------------|
| `performance.MemoryLeakDemo` | Unbounded cache → OOM | Heap dump + Eclipse MAT |
| `performance.CpuHogDemo` | O(n) list scan as bottleneck | JFR / async-profiler flame graph |
| `performance.GcPressureDemo` | Excessive garbage → GC pauses | GC log analysis |

**Commands for live demo:**
```bash
# Memory leak with heap dump
java -Xmx64m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=./heap.hprof \
     -cp target/classes com.debugdemo.performance.MemoryLeakDemo

# CPU profiling with JFR
java -cp target/classes com.debugdemo.performance.CpuHogDemo &
jcmd <pid> JFR.start duration=10s filename=cpu.jfr

# GC logging
java -Xlog:gc*:file=gc.log:time,uptime,level,tags \
     -cp target/classes com.debugdemo.performance.GcPressureDemo

# Manual thread dump
jps
jstack <pid>
```

---

### 6. Advanced IntelliJ Debugger Features (Bonus / Extended Session)

Inspired by Shai Almog's IntelliJ debugging masterclass. These demos showcase
features most developers never discover.

#### Copy Object as JSON (The Killer Trick)

| Demo | What it shows |
|------|---------------|
| `evaluate.JsonCopyDemo` | Pause at breakpoint → Evaluate Expression → paste the ObjectMapper one-liner → get pretty JSON of any object |

**The one-liner to save forever:**
```java
new com.fasterxml.jackson.databind.ObjectMapper()
    .setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    .writerWithDefaultPrettyPrinter()
    .writeValueAsString(myObject)
```
Right-click the result → "Copy Value" → paste into a REST client, test fixture, or bug report.

#### Advanced Control Flow

| Demo | What it shows | How to demo |
|------|---------------|-------------|
| `advanced.ForceReturnDemo` | Return fake data from a method mid-execution | Breakpoint in `fetchUserData()` → Force Return → `Map.of("name","FAKE","role","admin")` |
| `advanced.WatchPointDemo` | Field-level breakpoints on the `balance` field | Click gutter on field → diamond icon → configure read/write/conditional |
| `stepping.StepMechanicsDemo` | Now also covers Force Return + Show Method Return Value | Enable "Show method return values" in Settings → Debugger |

#### Object & Memory Inspection

| Demo | What it shows | How to demo |
|------|---------------|-------------|
| `advanced.ObjectMarkingDemo` | Assign a global label to an object, use it in conditional breakpoints | Right-click variable → Mark Object → name it "tracked" → use `order == tracked` |
| `advanced.MemoryInspectionDemo` | Track allocations between breakpoints, find leaks | Memory tab → Track New Instances → resume → see the diff |
| `advanced.DataFilteringDemo` | Filter 10K pixels/500 employees/1K log lines by expression | Variables panel → right-click array → Filter → `this.contains("ERROR")` |

#### Advanced Rendering & Streams

| Demo | What it shows | How to demo |
|------|---------------|-------------|
| `advanced.StreamDebuggerDemo` | Multi-stage stream pipeline: filter → map → sorted → groupBy | Breakpoint on stream → "Trace Current Stream Chain" button |
| `advanced.CustomRendererDemo` | `@Debug.Renderer` annotation for team-wide consistent display | Compare Variables view before/after enabling renderers. Sensitive data (auth tokens) hidden by default. |

#### Async Debugging

| Demo | What it shows | How to demo |
|------|---------------|-------------|
| `threading.AsyncStackTraceDemo` | CompletableFuture chains with glued stack traces | Breakpoint in async lambda → stack trace shows the originating thread |

#### Features to Mention (No Demo Needed)

| Feature | What it does |
|---------|--------------|
| **Jump to Line** (plugin) | Drag instruction pointer to any line — finer than Drop Frame |
| **Catch All Exceptions** with class filter | Break on all exceptions EXCEPT JDK internals — `java.*` excluded |
| **Thread Grouping** | Group threads by hierarchy in the Threads panel — useful with Spring |
| **@Async.Schedule / @Async.Execute** | JetBrains annotations to glue custom async stack traces |

---

## Suggested Demo Order (During Presentation)

**Core (45 min):**

1. **PrintVsLoggingDemo** — warm up, show the problem
2. **ConditionalBreakpointDemo** — immediate "wow" moment
3. **ExceptionBreakpointDemo** — show the hidden NPE
4. **LoggingBreakpointDemo** — no-code tracing (= Trace Points)
5. **StepMechanicsDemo** — step types + Force Return + Show Return Value
6. **EvaluateExpressionDemo** — pause, run arbitrary expressions
7. **JsonCopyDemo** — the ObjectMapper trick (audience loves this)
8. **HotCodeReplaceDemo** — fix bug live (audience likes this)
9. **BinarySearchDebuggingDemo** — technique, not just tools
10. **IntegerCacheDemo** + **AutoboxingNpeDemo** — audience quiz: "predict the output"
11. **DeadlockDemo** + `jstack` — production-relevant
12. **BugFixWorkflowTest** — run `mvn test`, show red→green
13. **MemoryLeakDemo** — heap dump if time allows

**Extended / Bonus (if time permits or for a longer session):**

14. **WatchPointDemo** — field breakpoints, track who changes state
15. **ObjectMarkingDemo** — mark and track instances across scopes
16. **StreamDebuggerDemo** — visual stream pipeline inspection
17. **CustomRendererDemo** — `@Debug.Renderer` for team-wide display
18. **MemoryInspectionDemo** — track new instances, find leaks
19. **DataFilteringDemo** — filter 10K items by expression
20. **AsyncStackTraceDemo** — glued stack traces for CompletableFuture

---

## Project Structure

```
src/main/java/com/debugdemo/
├── PrintVsLoggingDemo.java          # Section 1: Print vs Logging
├── RemoteDebuggingTarget.java       # Section 2: Remote debugging
├── model/
│   ├── Order.java                   # Shared domain model
│   ├── OrderProcessor.java          # Multi-step processing pipeline
│   └── UserRepository.java          # Simple repo for NPE demos
├── breakpoints/
│   ├── ConditionalBreakpointDemo    # Condition: order.getTotal() > 10000
│   ├── ExceptionBreakpointDemo      # Break on throw NullPointerException
│   ├── MethodBreakpointDemo         # Break on any call to getTotal()
│   ├── HitCountBreakpointDemo       # Skip to iteration 347
│   └── LoggingBreakpointDemo        # Print without suspending (Trace Points)
├── stepping/
│   └── StepMechanicsDemo            # Over/Into/Out/Run to Cursor/Force Return
├── evaluate/
│   ├── EvaluateExpressionDemo       # Alt+F8 playground
│   └── JsonCopyDemo                 # ObjectMapper → copy any object as JSON
├── hotswap/
│   └── HotCodeReplaceDemo           # Fix a bug without restarting
├── advanced/                        # Section 6: Advanced IntelliJ features
│   ├── ForceReturnDemo              # Force Return fake data from a method
│   ├── WatchPointDemo               # Field breakpoints (read/write/conditional)
│   ├── ObjectMarkingDemo            # Mark instances, track across scopes
│   ├── StreamDebuggerDemo           # Visual stream pipeline inspection
│   ├── CustomRendererDemo           # @Debug.Renderer annotation
│   ├── MemoryInspectionDemo         # Show Objects of Type + Track New Instances
│   └── DataFilteringDemo            # Filter large arrays/collections by expression
├── threading/
│   ├── RaceConditionDemo            # Lost increments on shared counter
│   ├── DeadlockDemo                 # ABBA deadlock + jstack detection
│   ├── ThreadDebuggingDemo          # Freeze/resume named threads
│   └── AsyncStackTraceDemo          # CompletableFuture glued stack traces
├── traps/
│   ├── IntegerCacheDemo             # Integer == Integer pitfall
│   ├── AutoboxingNpeDemo            # null unboxing → NPE
│   ├── ConcurrentModificationDemo   # Remove during iteration
│   ├── SilentOverflowDemo           # int * int wraps silently
│   └── StringEqualsDemo             # == vs .equals()
├── techniques/
│   ├── BinarySearchDebuggingDemo    # Bisect an 8-stage pipeline
│   ├── StackTraceReadingDemo        # 3 stack trace examples
│   └── MinimalReproDemo             # Complex → minimal repro
└── performance/
    ├── MemoryLeakDemo               # Unbounded cache → OOM
    ├── CpuHogDemo                   # O(n) bottleneck for profiling
    └── GcPressureDemo               # Excessive allocation → GC pauses

src/test/java/com/debugdemo/
├── traps/
│   ├── IntegerCacheTrapTest         # @ParameterizedTest boundaries
│   └── AutoboxingNpeTrapTest        # assertThatThrownBy
├── techniques/
│   └── BinarySearchDebuggingTest    # Failing test proves the bug
└── workflow/
    └── BugFixWorkflowTest           # Full red→green workflow + @CsvSource
```
