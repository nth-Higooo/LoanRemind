# Nhắc thu tiền

Ứng dụng Android offline-first hỗ trợ theo dõi và nhắc thu tiền lãi vay hàng tháng cho khoảng 100 người vay. Giao diện ưu tiên người dùng Việt Nam lớn tuổi.

## Trạng thái

Phase 01 — Project Foundation. Hiện chỉ có màn hình khởi động tối thiểu; các tính năng OCR, dữ liệu, camera và gửi thông báo chưa được triển khai.

## Phát triển

- Android native, Kotlin, Jetpack Compose và Material 3.
- Một module `app`, tổ chức theo các vùng `core`, `data`, `domain`, `document`, `messaging`, `feature`, `navigation`, `di`.
- Min SDK 26; không yêu cầu backend, tài khoản hay dịch vụ trả phí.

Xem [docs/PROJECT_STATUS.md](docs/PROJECT_STATUS.md) và [AGENTS.md](AGENTS.md) trước khi bắt đầu một phase.
