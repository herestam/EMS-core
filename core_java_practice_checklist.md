# Core Java Practice Checklist

A practical checklist to keep Core Java sharp alongside Spring Boot and AI-assisted coding.

## 1. Virtual Threads (Project Loom) — Code & I/O Optimization
- [ ] Write a demo running 5,000–10,000 simulated I/O tasks (`Thread.sleep` or mock HTTP/DB calls) using `Executors.newVirtualThreadPerTaskExecutor()`, and compare latency and memory against `newFixedThreadPool`.
- [ ] Detect and avoid pinning (for example, holding `synchronized` across I/O; test switching to `ReentrantLock` and re-measure).
- [ ] Cap concurrency for constrained downstream resources (DB pools, rate-limited APIs) with `Semaphore` instead of unbounded parallelism.
- [ ] Attach correlation/request IDs or `ScopedValue` (if on a supported JDK) to trace logs across virtual threads.

## 2. Build Mini-Frameworks (Pure Java, No Spring)
### Mini IoC Container
- [ ] Define `@MyComponent` and `@MyAutowired` annotations.
- [ ] Scan a package (or register explicit classes) and instantiate beans with reflection.
- [ ] Wire dependencies (prefer constructor injection; fail clearly on circular dependencies).
- [ ] Add minimal lifecycle hooks such as `@MyPostConstruct` and a `close()` method.

### Mini HTTP Server
- [ ] Implement a server using `ServerSocket` and `ThreadPoolExecutor` (explicit `LinkedBlockingQueue` and `RejectedExecutionHandler`).
- [ ] Parse basic request lines, headers, and bodies; support `GET` and `POST` with status codes (`200`, `400`, `404`, `500`).
- [ ] Benchmark a traditional `ThreadPoolExecutor` against a virtual-thread-backed executor under concurrent load.

## 3. Read JDK Source Code in Your IDE
- [ ] Jump into `HashMap.put()` and `resize()` to inspect hashing, bucket indexing, and treeification (`TREEIFY_THRESHOLD`).
- [ ] Jump into `ArrayList.add()` and `grow()` to inspect capacity growth math and array copy costs.
- [ ] Jump into `String.equals()`, `hashCode()`, and `StringBuilder.append()` to note internal encoding details (e.g., Latin-1 / UTF-16).
- [ ] Record 3–5 lines of notes per class covering invariants or surprising edge cases.

## 4. Debug & Reproduce Real Bugs (Then Fix Them)
- [ ] Reproduce a `Deadlock` (two locks acquired in opposite order), capture a thread dump (`jstack` or IDE) to pinpoint the blocked threads, and fix it with lock ordering.
- [ ] Trigger `ConcurrentModificationException` via `remove` inside a for-each loop, then fix it using `Iterator.remove()` or `removeIf()`.
- [ ] Trigger a lookup bug or leak (such as a `HashMap` key missing `equals`/`hashCode`, or an uncleaned `ThreadLocal`), observe the behavior, and fix it.

## 5. 15-Minute Pure Java Habit
- [ ] Disable AI autocomplete in practice files (for example, `*.java` inside a `java-core-kata` repo).
- [ ] Solve 2–3 problems per week (arrays/strings, frequency maps, two pointers/sliding window, heaps/queues) using only the JDK standard library.
- [ ] Rewrite solutions using streams or standard loops afterward, and verify time and space complexity.

## Suggested Cadence
- **Week 1:** Mini HTTP Server + Virtual Threads benchmarks
- **Week 2:** Mini IoC Container + JDK source reading notes
- **Week 3:** Bug reproduction lab + 15-minute kata routine