# Nhắc thu tiền

Ứng dụng Android offline-first hỗ trợ theo dõi và nhắc thu tiền lãi vay hàng tháng cho khoảng 100 người vay. Giao diện ưu tiên người dùng Việt Nam lớn tuổi.

## Trạng thái

Đã hoàn thành các phase nền tảng đến Phase 14. APK debug có thể build; OCR thực tế, thiết bị SMS/Zalo, mã hóa Room và backup portable vẫn cần kiểm chứng/triển khai riêng.

## Phát triển

- Android native, Kotlin, Jetpack Compose và Material 3.
- Một module `app`, tổ chức theo các vùng `core`, `data`, `domain`, `document`, `messaging`, `feature`, `navigation`, `di`.
- Min SDK 26; không yêu cầu backend, tài khoản hay dịch vụ trả phí.

Xem [docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md) và [AGENTS.md](AGENTS.md) trước khi bắt đầu một phase.

## Build nhanh

```sh
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export ANDROID_HOME=/home/hiennguyen/Android/Sdk
./gradlew :app:assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.
