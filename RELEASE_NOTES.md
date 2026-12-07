### ✨ Có gì mới ở bản v1.2.32

- **🎤 Sửa triệt để lỗi Lyrics bị lệch nhịp / không theo lời trên cả Android & Windows**:
  - **Tự nhận thời lượng thật của bài đang phát:** Khi bài được mở từ Recap, Đã thích, Playlist hay Chat (chưa có sẵn `durationSec`) hoặc là bản MV dài hơn bản Studio, app tự động đối chiếu lại đúng thời lượng thật ngay khi luồng nhạc sẵn sàng để lấy khớp phiên bản lời.
  - **Chấm điểm dấu thời gian thực tế (`Timestamp Span Fit`):** Tự loại các file LRC lỗi/cắt ngắn (vd: bản 110s của bài 4 phút) và ưu tiên bản MV có mốc thời gian thật thay vì bản copy-paste từ bản Studio bị lệch đoạn intro 20–30 giây.
  - **Hỗ trợ thẻ `[offset:±N]` chuẩn LRC & tốc độ phát (`playbackSpeed`):** Khi tua tốc độ `1.25x` / `1.5x` lời vẫn bám sát từng chữ.
  - **Độ lệch nhịp riêng cho từng bài + nút `Bản 1/N`:** Chỉnh nhịp bài này không còn làm lệch các bài kế tiếp; nếu bài có nhiều bản đồng bộ (Studio / MV), chạm 1 phát nút **`Bản 1/N`** để đổi ngay!
