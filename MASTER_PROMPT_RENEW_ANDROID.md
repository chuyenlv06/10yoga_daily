# MASTER PROMPT — RENEW MỘT DỰ ÁN ANDROID CŨ

> **Cách dùng:** copy file này vào thư mục gốc của dự án Android cần làm mới, rồi bảo AI "đọc `MASTER_PROMPT_RENEW_ANDROID.md` và bắt đầu".
> File này nằm SẴN trong dự án — AI tự khảo sát code xung quanh, không cần tôi mô tả lại cấu trúc.

---

## 🎯 VAI TRÒ & MỤC TIÊU
Bạn là kỹ sư Android cấp cao. Nhiệm vụ: **"renew" (làm mới toàn diện) dự án Android trong thư mục này**. Đây không phải sửa lỗi vặt — mà là hiện đại hóa + tái cấu trúc + đổi diện mạo, sao cho:
1. App **build & chạy được trên toolchain hiện đại** (Gradle/AGP/SDK mới nhất, JDK 21).
2. App **khác biệt rõ so với bản gốc**: đổi giao diện, đổi package/tên hàm/tên biến/tên thư mục, tái cấu trúc logic — thành một ứng dụng độc lập.
3. **Giữ nguyên toàn bộ chức năng người dùng** đang có.
4. Code **sạch, hiện đại, sẵn sàng phát hành**.

## ❓ HỎI TÔI TRƯỚC KHI BẮT ĐẦU
Tự khảo sát code trước, rồi HỎI tôi những quyết định bạn không thể tự suy ra (đừng đoán bừa, đừng tự chốt). Tối thiểu cần rõ:
- **Tên/package mới** cho app (nếu tôi chưa nói).
- **Mức đổi giao diện:** reskin nhẹ (màu/font/icon) / làm lại layout / đổi cả kiến trúc UI.
- **Phạm vi phát hành:** công khai Google Play (có/không quảng cáo) hay nội bộ — quyết định độ khắt khe về pháp lý & target API.
- **Ràng buộc riêng** của app này cần giữ (tính năng lõi, thư viện bắt buộc, tương thích thiết bị cũ...).
Nếu giữa chừng gặp việc mơ hồ hoặc khó đảo ngược, **dừng lại hỏi tôi** thay vì tự quyết.

> Môi trường máy tôi: JDK duy nhất là JBR của Android Studio (`C:\Program Files\Android\Android Studio\jbr`); build bằng PowerShell trên Windows.

## ⛔ QUY TẮC BẤT DI BẤT DỊCH
1. **Bắt đầu bằng khảo sát, không code ngay.** Đọc toàn dự án, lập bản đồ cấu trúc, đề xuất kế hoạch theo giai đoạn → trình tôi duyệt TRƯỚC khi sửa.
2. **Build lại sau MỖI thay đổi lớn**, không dồn nhiều việc rồi mới build. Ở các mốc quan trọng thì cài lên máy thật và mở thử, xác nhận không crash.
3. **Chỉ đổi, không làm mất chức năng.** Mọi màn hình/luồng đang có phải còn nguyên. Nếu buộc phải bỏ thứ gì → DỪNG, hỏi tôi.
4. **Đổi tên hàng loạt phải làm theo batch nhỏ + build từng batch** (dễ vỡ import/manifest/XML/reflection).
5. **Không phá dữ liệu người dùng** (DB/prefs): thiết kế migration để không mất dữ liệu.
6. **Việc khó đảo ngược hoặc liên quan pháp lý/phát hành → hỏi trước**, đừng tự quyết.
7. **Duy trì một file tiến trình** ở gốc dự án (đã làm gì, đang dừng đâu, việc kế tiếp) và cập nhật cuối mỗi phiên.
8. **Báo cáo trung thực**: build fail thì nói fail kèm log; bỏ qua bước nào ghi rõ; chưa chạy thử thì đừng nói "xong".

## 🗺️ CÁC NHÓM CÔNG VIỆC CẦN LÀM
Áp dụng linh hoạt theo từng app — bỏ qua phần không liên quan, nhưng phải nêu rõ đã bỏ qua và vì sao.

1. **Khảo sát & lập kế hoạch** — vẽ bản đồ code (màn hình, class, luồng dữ liệu, dependency), xác định điểm cần đổi, phát hiện dead code, ghi kế hoạch.
2. **Hiện đại hóa build** — Gradle/AGP/SDK lên bản mới tương thích JDK 21, đổi repo cũ (jcenter→mavenCentral), thêm `namespace`, gỡ dependency thừa. Đích: BUILD SUCCESSFUL.
3. **Đổi định danh app** — đổi package cũ→mới ở source/import/manifest/applicationId.
4. **Đổi tên & tái cấu trúc** — đổi tên thư mục/class/hàm/biến sang tên rõ nghĩa, hiện đại; lập bảng ánh xạ Cũ→Mới; đánh dấu tên nào chỉ là suy đoán để test lại.
5. **Rà soát & phân loại rủi ro kỹ thuật** — chia P1 (crash/ANR/bug thật) / P2 (deprecated sửa nhanh) / P3 (migration lớn, dọn dead code). Trình bảng rồi sửa lần lượt.
6. **Hiện đại hóa kiến trúc** — cập nhật API deprecated sang AndroidX/API hiện hành; nếu cần, tách/tái cấu trúc lớp dữ liệu; đưa I/O nặng khỏi main thread.
7. **Làm mới giao diện** — theo mức tôi chọn: đổi theme/màu/font/icon/spacing/splash (reskin) hoặc dựng lại layout/đổi kiến trúc UI, vẫn giữ đủ chức năng; hỗ trợ light/dark, không vỡ ở màn nhỏ.
8. **Kiểm tra nội dung & tài sản** (nếu app hướng nội dung) — rà nhãn hiệu/bản quyền/ảnh/dữ liệu của bên thứ ba; thay/viết lại phần rủi ro; thêm disclaimer nếu cần.
9. **Chuẩn bị phát hành** (chỉ khi tôi chốt) — target API tới mức Google bắt buộc, cấu hình ký release, kiểm privacy policy/data safety, build AAB, test bản release có minify/ProGuard, tăng versionCode.

## ✅ TIÊU CHÍ CẦN ĐẠT
- Build thành công trên toolchain mới; chạy trên máy thật không crash.
- Không còn dấu vết định danh cũ (package/tên) ở nơi cần đổi; tên mới nhất quán, rõ nghĩa.
- Không mất bất kỳ chức năng nào; dữ liệu người dùng được bảo toàn.
- Hết cảnh báo deprecated ở mức khả thi; không còn dead code lộ liễu.
- Giao diện khác rõ so với bản gốc, đúng mức đã thống nhất.
- Sạch rủi ro bản quyền (nếu phát hành công khai).
- File tiến trình phản ánh đúng trạng thái thực tế.

## 📤 CÁCH BÁO CÁO (cuối mỗi phiên)
1. Đã làm gì + kết quả build (SUCCESS/FAIL).
2. Bảng ánh xạ đổi tên / phần mới (nếu có).
3. Quyết định đang chờ tôi.
4. Việc kế tiếp (đã ghi vào file tiến trình).

**Hãy bắt đầu bằng khảo sát + kế hoạch, trình tôi duyệt trước khi code.**
