# Checklist Luyện Tập Core Java

Danh sách thực hành giúp giữ vững Core Java bên cạnh Spring Boot và các công cụ AI hỗ trợ viết code.

## 1. Virtual Threads (Project Loom) — Code & Tối ưu I/O-bound
- [ ] Viết demo chạy 5.000–10.000 tác vụ I/O giả lập (`Thread.sleep` hoặc gọi HTTP/DB mock) bằng `Executors.newVirtualThreadPerTaskExecutor()`, so sánh thời gian và bộ nhớ với `newFixedThreadPool`.
- [ ] Kiểm tra và tránh **pinning** (ví dụ: dùng `synchronized` kéo dài khi I/O; thử đổi sang `ReentrantLock` và đo lại).
- [ ] Giới hạn concurrency cho tài nguyên yếu (DB pool, rate-limited API) bằng `Semaphore` thay vì mở không giới hạn.
- [ ] Gắn correlation/request ID hoặc `ScopedValue` (nếu dùng JDK mới) để trace log qua các virtual thread.

## 2. Tự tay build Mini-Framework (Java thuần, không Spring)
### Mini IoC Container
- [ ] Tạo annotation `@MyComponent` và `@MyAutowired`.
- [ ] Quét package (hoặc đăng ký danh sách class), khởi tạo instance bằng Reflection.
- [ ] Inject dependency (ưu tiên constructor injection; xử lý/báo lỗi rõ khi gặp circular dependency).
- [ ] Thêm lifecycle hook tối giản kiểu `@MyPostConstruct` và hàm `close()`.

### Mini HTTP Server
- [ ] Dùng `ServerSocket` + `ThreadPoolExecutor` (có `LinkedBlockingQueue` và `RejectedExecutionHandler` rõ ràng).
- [ ] Parse request line, headers, body cơ bản; hỗ trợ `GET` và `POST`, trả status code (`200`, `400`, `404`, `500`).
- [ ] Thử nghiệm so sánh pool `ThreadPoolExecutor` truyền thống vs executor dùng Virtual Threads dưới tải concurrent.

## 3. Đọc mã nguồn JDK ngay trong IDE
- [ ] `Ctrl/Cmd + Click` vào `HashMap.put()` & `resize()`: đọc cách tính hash, bucket, treeify (`TREEIFY_THRESHOLD`).
- [ ] Đọc `ArrayList.add()` & `grow()`: đọc công thức tăng capacity và chi phí copy mảng.
- [ ] Đọc `String.equals()` & `hashCode()` (và `StringBuilder.append()`): nắm rõ Latin1/UTF16 coder nếu có.
- [ ] Ghi 3–5 dòng note ngắn cho mỗi class về *invariant* hoặc *edge case* khiến bạn bất ngờ.

## 4. Debug & Gây lỗi thật (Rồi tự sửa)
- [ ] Tạo `Deadlock` (2 lock ngược thứ tự), chụp thread dump (`jstack` / IDE) để chỉ ra đúng 2 thread bị khóa, sau đó sửa bằng lock ordering.
- [ ] Gây `ConcurrentModificationException` bằng `for-each` khi `remove`, sửa bằng `Iterator.remove()` hoặc `removeIf()`.
- [ ] Tạo rò rỉ/sai logic kiểu `HashMap` key thiếu `equals`/`hashCode` (hoặc `ThreadLocal` không `remove()`), quan sát hành vi rồi sửa.

## 5. Thói quen 15 phút với Java thuần
- [ ] Tắt AI autocomplete trong file luyện tập (`*.java` trong repo `java-core-kata`).
- [ ] Mỗi tuần làm 2–3 bài (Array/String, HashMap frequency, Two Pointers/Sliding Window, Heap/Queue) chỉ dùng JDK standard library.
- [ ] Sau mỗi bài, tự viết lại lời giải bằng `Stream` hoặc vòng lặp chuẩn và kiểm tra độ phức tạp thời gian/không gian.

## Gợi ý nhịp chạy
- **Tuần 1:** Mini HTTP Server + Benchmark Virtual Threads
- **Tuần 2:** Mini IoC Container + Ghi chú đọc mã nguồn JDK
- **Tuần 3:** Lab gây & sửa lỗi thật + Thói quen Kata 15 phút