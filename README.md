# Tecymisut Native

Ứng dụng nghe nhạc Android thuần siêu nhẹ (Kotlin + Jetpack Compose + Media3 ExoPlayer), giao diện OLED đen + loang màu theo ảnh bìa (120fps).

## Tính năng v1
- **YouTube Music trực tuyến**: Trang chủ gợi ý, tìm kiếm bài hát, phát nền + màn hình khoá (Media3 `MediaSessionService`), tự tải trước bài kế tiếp.
- **Nhạc offline trên máy**: Quét `MediaStore` (MP3/M4A/FLAC...) và tìm chung với nhạc online.
- **Thư viện cục bộ**: Bài đã thích, phát gần đây, lịch sử tìm kiếm lưu gọn trong máy.
- **Siêu nhẹ**: R8 minify + shrink resources + chỉ đóng gói `arm64-v8a`.

## Tự build APK trên GitHub
Mỗi lần `git push` lên nhánh `main`, GitHub Actions tự chạy unit test và xuất `Tecymisut.apk` ở mục **Releases (Latest)**.
