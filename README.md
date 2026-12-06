# CPU Tuner Pro (No Root)

Ứng dụng Android giám sát CPU/RAM/pin dành cho thiết bị OPPO chưa ROOT.

## Tính năng
- Đọc tần số CPU từ sysfs khi ColorOS cho phép; nếu bị chặn sẽ hiện Không khả dụng.
- Ước tính tải CPU từ `/proc/stat` khi hệ thống cho phép đọc.
- Hiển thị số lõi logic, RAM đã dùng/tổng RAM, phần trăm pin và nhiệt độ pin.
- Hồ sơ Tiết kiệm pin / Cân bằng / Hiệu năng là hướng dẫn an toàn, không giả vờ thay đổi governor.
- Mở trang cài đặt tiết kiệm pin Android.

## Giới hạn không ROOT
Android không cho ứng dụng thông thường thay đổi trực tiếp governor, giới hạn min/max hoặc ép xung CPU. Muốn làm vậy cần ROOT, kernel hỗ trợ và kiểm tra tương thích chính xác. App này không ghi vào sysfs và không yêu cầu quyền ROOT.

## Tạo APK
Dự án dùng Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, compileSdk 35, minSdk 26.

### GitHub Actions (phù hợp nếu chỉ có điện thoại)
1. Tạo repository GitHub mới.
2. Tải toàn bộ nội dung thư mục `CPU-Tuner-Pro` lên repository, giữ nguyên thư mục `.github/workflows`.
3. Vào tab **Actions** → **Build CPU Tuner Pro APK** → **Run workflow** (hoặc chờ build tự chạy sau khi push).
4. Khi chạy thành công, tải artifact **CPU-Tuner-Pro-debug-APK** và giải nén để lấy `app-debug.apk`.

### Android Studio
Mở thư mục dự án, đồng bộ Gradle, chọn **Build > Build APK(s)**. APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`.
