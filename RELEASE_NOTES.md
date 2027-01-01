### Có gì mới — Xử Lý Triệt Để Lỗi Chuyển Thanh Công Cụ Từ 2 Bên (Trang Chủ / Hồ Sơ) Vào Giữa
- **Sửa dứt điểm lỗi khựng & lệch khi chuyển từ 2 bên (Trang chủ / Hồ sơ) vào giữa (Tìm kiếm · Rank · Thư viện)**:
  - Giữ ấm đủ cả 5 trang chính (`pagerKeepAlive`) sau khung hình khởi động và đưa sẵn `rankEntries` ra ngoài `HorizontalPager` — triệt tiêu hoàn toàn việc khởi tạo mới trang `Rank` ngay giữa nhịp lướt `Trang chủ → Tìm kiếm` hay `Hồ sơ → Thư viện`.
  - Sửa race điều kiện chụp ảnh khung hình rời đi (`pendingJumpCaptureRef`) khi nhảy xa từ **Trang chủ → Rank/Thư viện** hoặc **Hồ sơ → Rank/Tìm kiếm**, hết hoàn toàn hiện tượng khựng/nháy đen.
  - Gắn cử chỉ kéo liên tục thống nhất trên **toàn bộ hàng 3+1** (cả Android lẫn Web): đặt tay trực tiếp từ ô tròn **Trang chủ** kéo sang phải hoặc từ ô tròn **Hồ sơ** kéo sang trái đều trượt mượt 1:1 theo ngón tay và hiện giọt nước đối xứng tuyệt đối.
  - Chặn 100% recompose giữa nhịp bung/thu ô tròn Hồ sơ & rời 2 ô tròn (chuyển `CrystalOrbActiveRing`, nhãn 3 tab, `slotVisibilityProvider` và `navScrubSlot` sang draw/graphicsLayer/`snapshotFlow`).

### Có gì mới — Gỡ 100 Font Tên Nặng Dung Lượng (~33 MB) & Giữ Nguyên Bản Vá Mượt Thanh Công Cụ
- **Gỡ toàn bộ 100 Font Tên mở rộng & 112 tệp `.ttf` đi kèm**: Giảm mạnh ~33 MB dung lượng APK Android và tài nguyên Web, giữ lại gọn nhẹ bộ **81 Font Tên** cốt lõi (bao gồm font sự kiện Tết & gacha).
- **Giữ nguyên toàn bộ bản sửa khựng thanh công cụ (`Tìm kiếm → Trang chủ` & `Thư viện → Hồ sơ`)**: Không dùng `BoxWithConstraints` (`SubcomposeLayout`), toàn bộ animation giọt nước đọc trong `drawBehind` (0 recompose), 1 pass `BlurEffect` phần cứng thuần và kéo mép trái/phải liên tục.

### Có gì mới — Thay Toàn Bộ 100 Font Tên Thành 100 Bộ Chữ .TTF Khác Nhau 100% & Xử Lý Triệt Để Khựng Thanh Công Cụ
- **100 Font Tên mới = 100 tệp font `.ttf` tiếng Việt riêng biệt (không lặp bất kỳ bộ chữ nào)**: Thay thế hoàn toàn 100 font dùng chung nét cũ bằng **100 bộ chữ TrueType khác nhau hoàn toàn** (đã kiểm tra mã chữ tiếng Việt `đ / ệ / ơ` và mã băm SHA-256 từng tệp, tải lười theo nhu cầu không làm chậm lúc mở app — từ *Bungee 3D Shade, Monoton Neon, Rubik Glitch, Nosifer Drip, Cinzel Decorative, Grenze Gothic, Jacquard Pixel, Tilt Prism 3D, Sixyfour CRT, Sedgwick Graffiti, Prata Couture...*).
- **Xử lý tận gốc lỗi khựng thanh công cụ khi chuyển Tìm kiếm → Trang chủ & Thư viện → Hồ sơ**:
  - Bỏ hoàn toàn `BoxWithConstraints` (`SubcomposeLayout` gây subcompose 72 lần/giây mỗi khi ô tròn Hồ sơ co giãn) sang `Box` thường + `liquidWaterMetaballFieldDeferred` (đọc toàn bộ vị trí giọt nước & pager ở giai đoạn `drawBehind`, **0 recompose** thanh công cụ).
  - Bỏ chuỗi FBO kép `createChainEffect(refract, blur)` trong `sharedDockBlurLayer` để chạy 1 pass `BlurEffect` phần cứng thuần (hết nghẽn FBO trên Mali/Immortalis 120Hz).
  - Sửa thao tác kéo thanh công cụ qua mép trái (**Tìm kiếm → Trang chủ**) và mép phải (**Thư viện → Hồ sơ**) trượt liên tục `1.0 → 0.0` và `3.0 → 4.0` thay vì nhảy cóc cứng 1 khung hình.

### Có gì mới — Sửa Dứt Điểm Lỗi Khựng Khi Chuyển Tìm Kiếm → Trang Chủ & Thư Viện → Hồ Sơ
- **Chặn triệt để cơn bão recompose 120Hz của toàn màn hình `AppRoot`**: Trước đây `tabPagerState.currentPageOffsetFraction` bị đọc trực tiếp ở tầng gốc `AppRoot`, khiến mỗi khung hình lướt **Tìm kiếm → Trang chủ** hay **Thư viện → Hồ sơ** đều vẽ lại toàn bộ cây giao diện. Nay truyền lambda `pagerPositionProvider` xuống riêng thanh đáy để 0 recompose toàn màn hình.
- **Bỏ ghi đúp texture toàn màn hình (`pagerCaptureLayer.record`) ở mọi khung hình thường**: Chỉ chụp đúng 1 khung hình duy nhất khi nhảy xa (`>= 2` trang), cắt giảm 50% tải GPU offscreen trong mọi thao tác chuyển tab kề nhau.
- **Không bao giờ tháo/lắp hay biên dịch lại AGSL `RuntimeShader` giữa chừng**: Giữ cố định shader giọt nước `liquidWaterMetaballField` + ô tròn **Hồ sơ** trong composition (đọc lò xo bung trong `Modifier.layout` thay vì recompose 72 khung hình/lần) và gom cache singleton `RuntimeShader` dùng chung.

### Có gì mới — Mở Rộng +100 Font Tên Mới (12 Bộ Chữ TTF Thật Mới · Tổng 181 Font)
- **Thêm 100 Font Tên mới trong Cửa hàng Gem (đồng bộ 1:1 Android & Windows/Web)**: Đi kèm **12 bộ chữ TrueType (.ttf) tiếng Việt mới tinh** (*Bebas Neue, Anton, Prata, Yeseva One, Alfa Slab One, Archivo Black, Bangers, Sedgwick Ave Graffiti, Sigmar One, Patrick Hand, Kalam Brush, Righteous Art Deco*) để mỗi kiểu chữ trong 100 font mới có dáng nét thật sự khác biệt rõ rệt (từ điện ảnh, tạp chí thời trang, truyện tranh, graffiti phố, nhật ký lofi cho tới nghệ thuật Art Deco).
- **Phân cấp độ hiếm & giá Gem cân đối (`Hiếm · Sử Thi · Huyền Thoại · Thần Thoại`)**: Toàn bộ 100 font mới có bản xem trước trực tiếp tên bạn ngay trong Cửa hàng và đồng bộ đầy đủ lên Hồ sơ công khai / Bảng xếp hạng.

### Có gì mới — Sự kiện Tết Đinh Mùi 2027 (LIMIT · Xuân 2027), Gameplay Kích Pháo Hoa Mới & Reset Lượt Nghe Tháng Chuẩn Xác
- **Chuyển trọn vẹn sang Sự kiện Tết Đinh Mùi 2027 (gỡ bỏ Giáng Sinh 2026 trên Android & Windows/Web)**: Thẻ vuông **Tết 2027** phong cách sơn mài đỏ-vàng gọn gàng đặt ngay cùng hàng playlist *Phát gần đây*, kèm 4 Khung AVT Tết vẽ Canvas mới, 3 Nền động Tết (`Pháo Hoa Giao Thừa`, `Vườn Mai Đào`, `Phố Đèn Lồng`), 14 món Hiệu ứng & Font Thư Pháp Tết trong **Máy Quay Tết** và 5 nhiệm vụ ngày nhận Vé Tết (toàn bộ đồ Giáng Sinh 2026 ai đã đổi vẫn được giữ nguyên trong kho).
- **Gameplay mini-game hoàn toàn mới — Kích Pháo Hoa Canh Nhịp Giao Thừa (25 giây)**: Thay thế hoàn toàn cơ chế hứng đồ rơi cũ bằng lối chơi canh nhịp vòng sáng thu sát lõi để kích nổ pháo hoa **HOÀN HẢO!** (`Pháo Đỏ +6`, `Lồng Đèn Vàng +10`, `Múa Lân FEVER ×2 +3s`, né `Pháo Xịt -4`).
- **Sửa lỗi BXH Tháng reset thời gian nghe nhưng không reset lượt nghe (`monthPlays`)**: Đồng bộ và tự động đưa cả `monthSeconds` lẫn `monthPlays` về `0` khi sang tháng mới trên cả Android lẫn Windows/Web, giữ nguyên tổng lượt nghe toàn thời gian (`totalPlays`).

### Có gì mới — Khắc phục triệt để lỗi khựng lâu khi bấm 2 ô tròn Trang chủ / Hồ sơ trên thanh Liquid 3+1
- **Gộp 4 lượt GPU Blur + AGSL thành 1 lượt duy nhất & cache sẵn shader (hết khựng 100% khi bung/nẩy 2 ô tròn)**: Trước đây mỗi khung hình thanh `Liquid 3+1` co giãn khi chuyển qua **Trang chủ** hoặc **Hồ sơ** đều biên dịch lại AGSL `RuntimeShader` hàng chục lần liên tiếp gây nghẽn GPU. Nay toàn bộ thanh dock dùng chung 1 lớp nền mờ GPU duy nhất (`sharedDockBlurLayer`) và cache shader 1 lần trọn vòng đời.
- **Loại bỏ vẽ đúp toàn màn hình (`drawContent` 2 lần/khung hình) & tối ưu chuyển trang tức thì**: Vẽ trực tiếp `pagerCaptureLayer` sau khi ghi (giảm 50% tải vẽ mọi khung hình), đưa sẵn dữ liệu Trang chủ ra ngoài `HorizontalPager` và đọc lò xo nẩy ô tròn trực tiếp trong `graphicsLayer` (0 recompose).

### Có gì mới — Hộp Lưu Vé Recap, Câu Hỏi Tương Tác & Thứ Hạng Người Nghe Của Nghệ Sĩ
- **Hộp Vé Lưu Niệm (Saved Ticket Vault — đồng bộ Cloud Android & Windows/Web)**: Bấm **★ Lưu vào Hộp Vé** ngay trên Cuống Vé trang cuối để cất giữ từng kỳ Recap (`2026`, từng tháng...) và mở lại xem nguyên vẹn cuống vé đục lỗ + mã vạch + xuất PNG bất cứ lúc nào.
- **2 màn Câu hỏi tương tác (Mini-Quiz) trong Tập San 2026**:
  - **Câu hỏi #01 (Đoán Bài Hát #1)**: Chọn A/B/C trước khi đĩa than 12" trượt ra khỏi bìa và cần kim hạ xuống quay `33⅓ RPM`.
  - **Câu hỏi #02 (Đoán Khung Giờ Vàng)**: Chọn khung giờ để kim Đỏ Son trên Đồng Hồ 24 Giờ quay tới đúng giờ vàng thực tế của bạn.
- **Xếp hạng người nghe thực tế của Nghệ sĩ #1 trên cộng đồng Tecymisut**: Hiển thị trực tiếp bạn là **Người nghe nhiều thứ `#X / Y` (`TOP Z%`)** của nghệ sĩ đó ngay trong chương Festival và in thẳng lên Cuống Vé lưu niệm + Poster PNG.

### Có gì mới — Recap 2026 Bản Đặc Sắc (Đĩa Than 12" Quay + Cần Kim, Obi Nhật, Đồng Hồ 24h & Cuống Vé Đục Lỗ)
- **6 chương Recap 2026 đậm chất vật lý thủ công (Anti-AI, không đụng hàng)**:
  - **01 · Bìa Đĩa Obi Nhật**: Dải Obi Đỏ Son chạy dọc mép phải (`STEREO · 33⅓ RPM · LP-2026`), số năm in tràn nền và dải sóng âm 12 tháng thật.
  - **02 · Studio VU Meter tương tác**: Chạm từng cột tháng `T1–T12` để di chuyển kim Đỏ Son đọc trực tiếp thời lượng & tỉ lệ so với tháng đỉnh.
  - **03 · Mâm Đĩa Than 12" trượt ra khỏi bìa + quay 33⅓ RPM + Cần kim hạ xuống**: Chạm thẳng vào mâm đĩa để hạ/nhấc cần kim và quay/dừng đĩa với vệt phản chiếu rãnh đĩa thực tế.
  - **04 · Áp-phích Lễ Hội Thụy Sĩ**: Chữ tên nghệ sĩ #1 in tràn nền poster kèm phân cấp `HEADLINER · CO-HEADLINER · SPECIAL GUEST · SUPPORT`.
  - **05 · Nhãn Băng Cassette C-90 + Đồng Hồ Mâm Đĩa 24 Giờ**: Mặt đồng hồ 24 vạch hiển thị cường độ nghe theo 4 khung giờ và kim Đỏ Son chỉ chính xác Giờ Vàng.
  - **06 · Cuống Vé Concert Đục Lỗ + Mã Vạch Tất Định + Dấu Mộc Đỏ Nghiêng `-11°`**: Xuất nguyên bản sang Poster PNG `1080×1920`, kèm vệt sáng giấy láng & mép trang xếp chồng khi lật sách 3D.

### Có gì mới — Recap 2026 Ấn Bản Tạp Chí (Anti-AI) + Hiệu Ứng Lật Trang 3D như Sách
- **Tự động mở thẳng Recap Năm 2026 khi sang đầu năm 2027**: Khắc phục hoàn toàn tình trạng mặc định vào Tháng 1/2027 rỗng `0s` trên cả Android và Windows/Web; tự nhận diện dữ liệu năm 2026 và cho chuyển đổi linh hoạt theo từng năm, tháng hoặc toàn bộ lịch sử.
- **Thiết kế lại toàn bộ Recap theo phong cách Tạp chí in & Bìa đĩa than (Anti-AI)**: Tạm biệt nền gradient tím-hồng chói mắt và hộp chồng hộp kiểu AI — thay bằng bảng màu **Obsidian Ink · Giấy kem Archival (`#F4EFE6`) · Mực Carbon · Đỏ Son (`#D9381E`) · Đường kẻ mảnh `0.75dp`**, kiểu chữ số lớn sắc nét và danh sách bài hát đánh số bìa đĩa `01 · 02 · 03`.
- **Trải nghiệm Lật Trang 3D theo gáy sách (`rotationY` + bóng gập nếp giấy) qua đủ 6 chương**: Bìa đĩa 2026, Nhịp điệu 12 tháng (biểu đồ Thụy Sĩ + Giờ vàng), Bài hát #1 kèm đĩa than ló mép bìa, Nghệ sĩ #1 (nền Thông lì), Chân dung gu nhạc (nền Espresso + thanh khung giờ) và Phiếu lưu niệm xuất Poster PNG `1080×1920` phong cách giấy in.

### Có gì mới — Khôi phục đúng Thanh công cụ cũ 5 mục nguyên bản (đổi qua lại với Liquid 3+1)
- **Đưa lại nguyên bản Thanh công cụ cũ 5 mục (`Trang chủ · Tìm kiếm · Rank · Thư viện · Hồ sơ`)**: Đổi 1 chạm trong **Cài đặt → Thanh công cụ đáy** (`Liquid 3+1` ↔ `Thanh cũ (5 mục)`) — giữ trọn trải nghiệm kéo 1:1 qua cả 5 trang quen thuộc của bản cũ, không dùng GPU backdrop blur nền nặng (nhẹ cho máy yếu, bật thêm Chế độ máy yếu sẽ tắt luôn shader giọt nước).

### Có gì mới — Cho phép đổi qua lại Thanh công cụ Liquid 3+1 & Thanh cũ 5 mục siêu nhẹ cho máy yếu
- **Tùy chọn đổi kiểu Thanh công cụ đáy trong Cài đặt (`Liquid 3+1` ↔ `Thanh cũ (Nhẹ)`)**: Người dùng máy yếu có thể chuyển ngay sang **Thanh cũ 5 mục** (`Trang chủ · Tìm kiếm · Rank · Thư viện · Hồ sơ`) nền tối lì gọn gàng — tắt hoàn toàn GPU backdrop blur và shader giọt nước SDF cho thanh đáy để tiết kiệm pin và mượt tuyệt đối; bất cứ lúc nào cũng đổi lại **Liquid 3+1** chỉ với 1 chạm (đồng bộ trên cả Android lẫn Windows/Web).

### Có gì mới — Thanh Dock Liquid Glass 3+1, Kéo mở trình phát 1:1, Theme Kính Xuyên Thấu & Khung AVT sạch viền
- **Thanh Dock nổi Liquid Glass `3 + 1` với kính mờ GPU thật (`Blur 5px` · `Dark 25%` · viền bắt sáng 135°)**: Tách riêng nút tròn **Trang chủ** bên trái, thanh kính 3 mục (`Tìm kiếm · Rank · Thư viện`) giữ giọt nước trong suốt + nẩy cục bộ theo từng nút, kèm nút mũi tên không viền `›` bung nút tròn **Hồ sơ** đàn hồi và lớp nền chuyển mượt (Bottom Scrim) đồng bộ với Mini-Player.
- **Kéo Mini-Player lên ↔ Full Player xuống bám tay 1:1 + Thanh tua sóng M3 Expressive trên mọi giao diện**: Nắm trực tiếp thanh Mini-Player kéo lên (hoặc kéo Full Player xuống) để morph liền mạch kèm ảnh bìa bay mượt và nẩy lò xo; thanh tua nhạc lượn sóng sống động khi phát và duỗi phẳng nở đàn hồi khi kéo trên tất cả các theme (trừ Chế độ máy yếu).
- **Thêm theme riêng `Kính Xuyên Thấu` (`Translucent Glass`)**: Khi kéo trình phát nhạc lên, màn hình ngoài phía sau được làm mờ kính thật để nhìn xuyên qua nền trình phát; toàn bộ các theme khác giữ nền kín và vẫn dùng chung cử chỉ kéo 1:1.
- **Làm sạch hoàn toàn khung Avatar Hồ sơ & Bảng xếp hạng**: Bỏ viền tròn thô quanh avatar khi đang đeo khung, xoá hào quang mờ phía sau khung và nới vùng hiển thị các khung có cánh/vương miện không bị cắt mép.

### Có gì mới — Sửa triệt để lỗi xem Hồ sơ người khác chỉ hiện 1 bậc Rank
- **Sửa lỗi Bảng xếp hạng Android ghi đè danh sách Rank đĩa trên Cloud**: Trước đây màn Bảng xếp hạng dùng `allRecap.topTracks` (chỉ gồm tối đa 10 bài đã nghe trọn vẹn 100%) để đẩy lại lên Hồ sơ công khai, làm mất các đĩa Rank Sắt/Đồng/Bạc khác. Nay toàn bộ màn hình dùng chung một bộ tính `rankedTracks` từ đầy đủ lịch sử nghe (tối đa 80 đĩa).
- **Bảo vệ & tự động khôi phục Rank đĩa khi đồng bộ và khi xem Hồ sơ người khác**: Cả Android và Windows/Web luôn gộp `rankedTracks` giữa bản mới và các bản lưu gần nhất trên Cloud (không bao giờ ghi đè mất đĩa đã lên hạng), đồng thời hiển thị rõ tên bậc Rank + thời lượng nghe trên từng dòng trong Hồ sơ công khai.

### Có gì mới — Lưới đủ 6 bậc Rank trong Hồ sơ & Đồng bộ đầy đủ đĩa Rank lên Hồ sơ công khai
- **Hiện trọn vẹn cả 6 bậc Rank (Kim Cương · Bạch Kim · Vàng · Bạc · Đồng · Sắt) dạng lưới 3×2 trong Hồ sơ**: Bỏ kiểu cuộn ngang 1 dòng bị che mất bậc Đồng & Sắt trên màn hình điện thoại; tô sáng màu bậc cho các hạng đã có bài.
- **Sửa lỗi đồng bộ Hồ sơ công khai bị kẹt số đĩa Rank cũ**: Khi tài khoản có nhiều đĩa Rank hơn bản lưu trên máy chủ, app tự động đồng bộ lại đầy đủ lên Hồ sơ công khai ngay lập tức.

### Có gì mới — Hiện toàn bộ Rank đĩa trong Hồ sơ, Gỡ 14 khung thử nghiệm & Cải thiện thông báo cập nhật
- **Hiện đầy đủ 100% bài hát đã lên hạng trong mục Rank của Hồ sơ cá nhân & Hồ sơ công khai**: Không còn bị cắt còn 6–8 bài hay chỉ hiện thanh đếm tổng — toàn bộ đĩa đã lên hạng nay hiển thị trực tiếp trong Hồ sơ (chạm vào bài là phát ngay) và đồng bộ lên hồ sơ công khai tối đa 80 đĩa.
- **Gỡ hoàn toàn 14 khung thử nghiệm (4 Lottie + 10 PEAK thử nghiệm) khỏi bản chính**: Không còn hiển thị hoặc mở miễn phí các khung thử nghiệm chưa phát hành, đồng thời giữ nguyên 4 khung Giáng Sinh 2026 `LIMIT` và toàn bộ khung chính thức.
- **Cải thiện độ ổn định thông báo cập nhật Android**: Thêm tuyến dự phòng không giới hạn rate-limit qua `/releases/latest` (redirect 302) để không bao giờ bị mất bản Android khi danh sách phát hành Windows nhiều hơn 10 bản.

### Có gì mới — Sửa lỗi tìm kiếm HTTP 403 (YouTube WAF) trên Android & Windows
- **Khắc phục triệt để lỗi `HTTP 403` khi tìm kiếm nhạc**: Tự động lấy & lưu phiên `visitorData` (`X-Goog-Visitor-Id`) kèm header client YouTube 2026 mới (`X-YouTube-Client-Name`, `X-YouTube-Client-Version`, `SOCS=CAI`), tự làm mới phiên và thử lại nếu gặp 403, đồng thời dự phòng đọc trực tiếp trang tìm kiếm YouTube (`ytInitialData`) khi API bị chặn theo IP.

### Có gì mới — Máy Gacha Kẹo Bi trong Sự kiện Giáng Sinh, +100 Font/Hiệu ứng Tên & Mini-game Đêm Tuyết Rơi mới
- **Sửa triệt để lỗi Font Gacha hiện miễn phí trong Cửa hàng**: Chặn hoàn toàn mọi Font & Hiệu ứng thuộc bể Gacha / Sự kiện `LIMIT` khỏi Cửa hàng Gem và khóa kiểm tra quyền sở hữu khi mua/trang bị trên cả Android lẫn Windows/Web.
- **Đưa Máy Gacha vào thẳng Sự kiện Giáng Sinh với máy xoay kẹo bi (Gumball Capsule Machine)**: Bấm xoay núm vặn kim loại 360° trực tiếp trên máy kính để bóng kẹo tung tăng, rớt xuống cửa thả và bung mở phần thưởng ngay bên trong tab **Máy Gacha** của Sự kiện.
- **Bổ sung +50 Phông chữ mới (tổng 72) & +50 Hiệu ứng Tên mới (tổng 81)**: Bao gồm **10 Hiệu ứng Tên Giáng Sinh Gacha** có hạt tuyết rơi, dải cực quang, tàn lửa lò sưởi & sao đêm bay trực tiếp qua tên cùng **15 Font Noel LIMIT**, cộng thêm **35 Font & 40 Hiệu ứng Tên** bán trong Cửa hàng.
- **Làm lại toàn bộ đồ họa & lối chơi Mini-game Đêm Tuyết Rơi 60–120fps**: Bầu trời đêm sao + trăng lưỡi liềm + dải cực quang + rừng thông tuyết phủ, vật phẩm vẽ chi tiết (Bóng Tuyết Pha Lê, Hộp Quà nơ 3D, Sao Bắc Đẩu có đuôi sao chổi, **Chuông Vàng Fever ×2 +3s**, Bom Than nứt dung nham), hỗ trợ **vuốt chém tia băng** kèm mảnh vỡ pha lê và rung nhẹ màn hình.

### Có gì mới — Lưới từng ô gọn đẹp cho Sự kiện Giáng Sinh & Trượt tab xa siêu mượt
- **Chuyển toàn bộ mục Nhiệm vụ & Đổi quà Sự kiện sang lưới từng ô đều đẹp**: Bỏ kiểu danh sách từng hàng dài ở cả Nhiệm vụ lẫn vật phẩm nổi bật — mọi nhiệm vụ và tất cả 12 vật phẩm đổi quà `LIMIT` nay nằm gọn trong lưới 2 cột cân đối trên cả Android và Windows/Web.

### Có gì mới — Chuyển tab xa siêu mượt (ghép 2 trang sát nhau, bỏ qua trang ở giữa)
- **Hết giật khi bấm nhảy tab xa (ví dụ từ trang 1 sang 3 hoặc 5)**: Cả Android (`rememberGraphicsLayer` GPU RenderNode) lẫn Windows/Web tự ghép trang hiện tại và trang đích nằm sát cạnh nhau, bỏ qua toàn bộ các trang ở giữa để trượt mượt đúng 1 màn hình như chuyển trang liền kề (giảm tải `beyondViewportPageCount = 1` trên Android).
- Kéo tay trực tiếp hoặc kéo giọt nước trên thanh đáy vẫn trượt 1:1 liên mạch qua đủ 5 trang.

### Có gì mới — Hồ sơ công khai hiển thị đầy đủ Nền động, Hiệu ứng, Khung, Danh hiệu & Rank đĩa
- **Xem Hồ sơ người khác đầy đủ 100% như Hồ sơ cá nhân**: Hiển thị trọn vẹn **Nền ảnh động + Hiệu ứng Thẻ gộp vào Banner (mờ chuyển mịn ở giữa)**, bộ đếm **Khung AVT / Danh hiệu / Rank**, và đủ 3 tab **Đã đạt được không viền** (**Khung AVT**, **Danh hiệu**, **Rank đĩa** — chạm vào đĩa có Rank để nghe ngay).
- **Đồng bộ Cloud `profileBanner` & `rankedTracks`**: Tự động đồng bộ nền ảnh động và tối đa 18 đĩa đã lên hạng lên hồ sơ công khai trên cả Android lẫn Windows/Web.

### Có gì mới — Ô Sự kiện bông tuyết rơi ở Trang chủ & Thiết kế lại bố cục Sự kiện
- **Ô Sự kiện Giáng Sinh 2026 vừa vặn ngay ngoài Trang chủ**: Có biểu tượng bông tuyết sắc nét, tuyết rơi nhẹ 60fps và số Bóng tuyết hiện tại để bấm vào chơi 1 chạm.
- **Thiết kế lại bố cục màn Sự kiện gọn gàng, tự nhiên (không còn hộp chồng hộp kiểu AI)**: Header mở 1 hàng + tab gạch chân tối giản, HUD nổi thẳng trong màn chơi Hứng Tuyết (bỏ hộp thông số thừa & hộp thoại lồng trong màn chơi), danh sách nhiệm vụ kẻ mảnh liền mạch và mục đổi quà có vật phẩm nổi bật + lưới thoáng 2 cột.

### Có gì mới — Gộp Hiệu ứng Thẻ thành Banner & Mờ chuyển mịn giữa thẻ Hồ sơ
- **Đưa toàn bộ 32 Hiệu ứng Thẻ (Card VFX) lên làm Banner đỉnh thẻ Hồ sơ (cả Hồ sơ cá nhân & Hồ sơ công khai)**: Xóa VFX rối phía sau chữ/thống kê ở thân dưới để mọi thông tin, số Khung/Danh hiệu và mục Đã đạt được cực kỳ sắc nét và dễ đọc.
- **Lớp mờ chuyển mượt ở giữa (`blur` + gradient 5 bậc)**: Nối phần Banner hiệu ứng phía trên với phần thân đen lì `#111214` phía dưới một cách tự nhiên, không còn ranh giới cứng hay chói mắt.

### Có gì mới — Hồ sơ Discord tối giản đơn sắc (Anti-AI), Tab Rank ở thanh công cụ & Mini-game 60–120fps
- **Tối giản Hồ sơ Discord sang nền đen lì đơn sắc (`#111214`), bỏ toàn bộ nút/viền gradient màu mè**: Xóa các nút gradient xanh-tím/đỏ-cam chói mắt, đưa nền mặc định về xám than tối giản (không đốm sáng màu mè), giữ đúng 2 nút gọn `Tùy chỉnh hồ sơ · Cửa hàng` trong thẻ, đưa Sự kiện Noel & Gacha Tên xuống danh sách menu đơn sắc bên dưới, hiển thị rõ số Khung/Danh hiệu/Rank và xóa sạch viền hộp quanh khung.
- **Đưa tab `Rank` (Phòng trưng bày đĩa nhạc) thẳng xuống thanh công cụ đáy & thanh bên**: Không còn phải vào sâu trong Thư viện — chuyển 1 chạm giữa `Trang chủ · Tìm kiếm · Rank · Thư viện · Hồ sơ` kèm trượt trang liên mạch.
- **Tối ưu Mini-game Hứng Tuyết 60–120fps siêu mượt & cân bằng lại giá quà SK Noel**: Viết lại vòng lặp game bằng `withFrameNanos` (không recompose Compose từng khung hình) trên Android và Canvas DPR không `shadowBlur` trên Windows/Web; nâng giá đồ `LIMIT` (`260–1.200❄`), cân bằng điểm hứng (`+1/+3/+6/-3`, max Combo ×2) và nhiệm vụ nhận Vé cho xứng tầm hàng hiếm.
- **Gom lại thành 1 Hồ sơ Discord gọn gàng, hết lỗi đè khung & xóa sạch viền thừa**: Căn lại banner mờ dần nối nền + avatar không còn lệch đè, bỏ lưới nút trùng lặp, hiển thị rõ bộ đếm **số Khung AVT (`X/70`), Danh hiệu (`Y/89`), Rank đĩa** (kể cả khi người khác bấm xem hồ sơ công khai) và **xóa toàn bộ khung viền hộp** quanh các mục khung/danh hiệu/rank đã đạt được.

### Có gì mới — Hồ sơ kiểu Discord, Sự kiện Giáng Sinh 2026 LIMIT, Gacha Font & Phòng đĩa Rank Valorant
- **Hồ sơ kiểu Discord rộng rãi + Mục "Đã đạt được"**: Nâng cấp thẻ Hồ sơ với **Nền ảnh động 60fps** ở đỉnh thẻ, avatar lớn chèn banner kèm chấm trạng thái xanh và khu **Đã đạt được** gồm 3 tab trực quan (**Danh hiệu đạt được**, **Khung AVT đạt được**, **Rank đĩa đạt được**).
- **Sự kiện Giáng Sinh 2026 (`LIMIT · Đông 2026`) + Mini-game Hứng Bóng Tuyết**: Làm nhiệm vụ ngày nhận Vé Sự Kiện, chơi mini-game 20 giây hứng Bóng Tuyết / Quà Vàng / Sao Băng (Combo ×3) để đổi **4 Khung AVT 3D LIMIT**, **3 Nền ảnh động LIMIT**, **2 Danh hiệu LIMIT**, **Hiệu ứng & Font Tên LIMIT** và Vé Gacha.
- **Gacha Font Tên & Hiệu Ứng Tên (Phân cấp hiếm chuẩn mới)**: Giảm 50% cả số lượng bể lẫn tỉ lệ Thần Thoại (`0.75%`), Huyền Thoại (`3.25%`) và Sử Thi (`13.5%`) — chất lượng hiệu ứng & phông chữ đi xứng độ hiếm, có pity 60/20 và hỗ trợ quay bằng Vé Gacha.
- **Huy hiệu Rank kiểu Valorant & Phòng trưng bày đĩa nhạc**: Rút gọn thành 1 ô huy hiệu lục giác tinh gọn ngay cạnh tên nghệ sĩ (10p Sắt → 25h Kim Cương) và mở riêng **Thư viện → Phòng đĩa** chỉ trưng bày các bài đã lên hạng trên kệ đĩa than.
- **Thông báo cập nhật chống giới hạn API GitHub**: Bổ sung dự phòng trực tiếp qua `releases.atom` (không bị chặn 60 lượt/giờ) và hiển thị "Có gì mới" đồng bộ trên cả Android lẫn Windows/Web.

### Có gì mới — Kéo 4 trang liên mạch, Liquid Glass 26 & Sửa thông báo cập nhật
- **Kéo 4 trang liên mạch như 1 dải (`Trang chủ · Tìm kiếm · Thư viện · Hồ sơ`)**: Chuyển sang `HorizontalPager` trên Android và thanh panoramic GPU trên Windows/Web — kéo giọt nước trên thanh đáy trượt trang bám tay 1:1, không còn chớp fade hay tải lại giao diện.
- **Liquid Glass 26 giọt nước thật & tách riêng theme Motion Pro**: Nâng cấp shader giọt nước SDF metaball đơn sắc với thanh điều hướng / MiniPlayer bo tròn viên thuốc đồng bộ; thêm lựa chọn theme **Motion Pro (Fluid Mesh)** riêng biệt trong Cài đặt.
- **Xếp hạng Recap theo tổng thời gian nghe**: Top bài hát và Top nghệ sĩ trong Recap nay xếp chuẩn theo tổng giờ/phút nghe thay vì chỉ đếm lượt phát.
- **Gợi ý thể loại nhạc trẻ chuẩn hơn & không còn mất mục Đề xuất khi bấm Dislike**: Làm mới toàn bộ 21 thể loại bằng nghệ sĩ hiện đại (2023–2026), tự lọc liên khúc/nhạc xưa/phòng trà dài quá 11 phút, tự nạp bài mới khi dislike gần hết và luôn giữ nút Tải bài mới / Đổi thể loại trên cả Android & Windows/Web.
- **Thông báo cập nhật & "Có gì mới" tự động theo bản phát hành thật**: Xóa sạch nội dung Khung AVT cố định cũ; hộp thoại chỉ hiện đúng 1 lần khi có ghi chú mới, không còn ép mở cửa hàng Khung AVT, và tự nhắc ngay khi có bản build mới hơn trong cùng ngày (Android & Windows).

### Có gì mới — Chống tắt nhạc khi khóa màn hình (Shift-Left Hardening · Android & Windows/Web)
- **Ghim cứng Foreground Service xuyên bài & chống `ForegroundServiceStartNotAllowedException` (Android 12–16 / OriginOS / HyperOS)**:
  - Đăng ký `addSession` ngay từ `PlaybackService.onCreate()`, chủ động nâng `PlaybackService` lên Foreground ngay khi bấm phát và ghim liên tục `ServiceCompat.startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)` xuyên suốt lúc chuyển bài (`STATE_ENDED`), đang giải mã link YouTube, thử lại lỗi mạng (`STATE_IDLE`) hoặc cập nhật ảnh bìa ngầm — chặn triệt để việc Media3 tự hạ `stopForeground` lúc tắt màn hình khiến hệ thống chặn bật lại và đóng băng tiến trình.
- **Tách riêng tạm dừng AudioFocus ngắn hạn khỏi nút Pause của người dùng**: Âm khóa màn hình, chuông thông báo hoặc cuộc gọi đến (`AUDIOFOCUS_LOSS_TRANSIENT`) không còn làm dính cờ `userPaused = true` hay thả mất WakeLock/Foreground; hết chuông nhạc tự hát tiếp ngay cả khi màn hình đang tắt.
- **Gia hạn CPU WakeLock 60 phút kèm nhịp tim làm mới 5 phút + dọn cache URL theo IP mạng**:
  - Nghe bài dài / Nonstop 45 phút hoặc playlist nhiều giờ liên tục lúc tắt màn hình không còn bị hết hạn WakeLock 15 phút như trước.
  - Tự động xóa cache URL `googlevideo` gắn IP cũ ngay khi máy đổi giữa Wi-Fi ↔ 4G/5G lúc bỏ túi quần, giảm TTL cache xuống 25 phút và tự loại bỏ luồng lỗi trên Deck phụ Crossfade.
- **Nút "Bật 1 chạm" chống tối ưu pin hãng máy + sửa chuẩn Binder màn hình khóa Vivo OriginOS**: Hiện thẻ nhắc 1 chạm gọn ngay trên MiniPlayer nếu máy chưa cấp quyền chạy nền không giới hạn, bổ sung lối tắt mở thẳng trang Tự khởi chạy / Chạy nền của OriginOS, HyperOS, ColorOS, OneUI và sửa `onBind` trả đúng `MediaBrowserService` cho màn hình khóa / Atomic Island của Vivo.
- **Windows Desktop & Web/iOS PWA**: Tắt toàn bộ cơ chế bóp timer / đóng băng cửa sổ ẩn của WebView2, giữ tiến trình âm thanh Windows không bị Modern Standby ru ngủ khi tắt màn hình (`SetThreadExecutionState` không ngăn tắt màn hình), và tích hợp đầy đủ `navigator.mediaSession` + tự đánh thức `AudioContext` khi khóa máy.

### Có gì mới ở bản v1.2.44 (Android) · v1.2.41 (Windows/Web)
- **Khoá cứng danh sách khi phát từ Lịch sử nghe & Nghe nhiều nhất**: Sửa lỗi bấm phát từ *Phát gần đây* / *Nghe nhiều nhất* trên Trang chủ dùng chế độ `AUTO_RADIO` khiến YouTube Autoplay tự chèn các bài lạ không có trong lịch sử vào hàng đợi. Giờ phát từ Lịch sử nghe (cả ở Trang chủ lẫn Thư viện) luôn phát chuẩn 100% các bài trong lịch sử và không bao giờ nhảy bài lạ.

### Có gì mới ở bản v1.2.43 (Android)
- **Tối ưu đa màn hình Android — Hồ sơ siêu gọn trên mọi dòng máy**:
  - Thêm bộ chuẩn hoá mật độ & giới hạn `fontScale` trong `Theme.kt` (`ResponsiveUiMetrics`): giữ nguyên 100% độ sắc nét trên màn lớn như Vivo X300 Pro, đồng thời tự kích chế độ gọn và chặn tràn chữ/kéo dài thẻ trên máy màn nhỏ/hẹp (360–390dp) hoặc bật cỡ chữ hệ thống to.
  - Tinh gọn toàn bộ màn **Hồ sơ (`ProfileScreen`)**: đổi lưới 2×2 tính năng sang dạng thẻ ngang gọn gàng (giảm ~200dp chiều cao tổng, không còn bị dài ngoằng trên máy màn ngắn), ép 1 dòng chống vỡ layout cho toàn bộ dòng phụ trong Hero Card.
  - Cộng chuẩn chiều cao thanh điều hướng 3 nút (`WindowInsets.navigationBars`) vào `contentBottomInset`, thu gọn banner đầu Trang chủ và giới hạn khung ảnh bìa Trình phát nhạc dọc theo cả chiều rộng lẫn chiều cao (`minOf(maxWidth, maxHeight)`) để không bao giờ bị cắt.

### Có gì mới ở bản v1.2.40
- **Chống tắt nhạc nền & không reset về 0:00 (Android & Windows/Web)**:
  - Bật `WAKE_MODE_NETWORK` cho ExoPlayer, bảo vệ `PlaybackService` lúc chuyển bài, và giữ `PlayerController` sống xuyên suốt tiến trình (không còn bị `MainActivity.onDestroy()` ngắt kết nối làm tắt nhạc hoặc reset hàng đợi khi chạy nền).
  - Tự phục hồi lỗi luồng/đổi mạng Wi-Fi ↔ 4G tối đa 2 lần tại **đúng giây đang nghe** (`startPositionMs`) thay vì phát lại từ `0:00`, đồng thời tự lưu & khôi phục bài đang nghe + hàng đợi + vị trí giây + Trộn/Lặp khi mở lại app trên cả Android và Windows/Web.
- **Mở rộng Lịch sử nghe (300 bài + tự khôi phục lịch sử cũ)**: Nâng giới hạn `recent` từ 40/60 lên **300 bài**, tự động khôi phục đầy đủ danh sách các bài đã nghe từ kho `listenEvents`, và bổ sung mục **Lịch sử nghe** riêng trong Thư viện kèm lối tắt ngay trên Trang chủ.
- **Tuyển tập tự động Top 50 (kiểu YouTube Music Replay Mix)**: Tự động xếp hạng tối đa **50 bài bạn nghe nhiều nhất** dựa theo lượt nghe hoàn chỉnh, tổng thời lượng, độ gần đây (7/30 ngày) và bài yêu thích — có mặt ngay trên Trang chủ và mục Tuyển tập / Thư viện ở cả Android lẫn Windows/Web, hỗ trợ Phát tất cả và Trộn bài không lặp.

### Có gì mới ở bản v1.2.39
- **Trộn bài Fisher-Yates không lặp (Android & PC/Web)**: Khắc phục triệt để lỗi bật trộn bài trong Playlist bị lặp quanh quẩn ~10 bài (có bài phát 3 lần trong khi nhiều bài 2 tiếng chưa ra). Bộ trộn bài mới đảm bảo phát trọn vẹn 100% danh sách mỗi lượt mới xáo lại vòng kế tiếp, cấm lặp liền kề khi sang vòng mới, đồng thời nút Quay lại (`Previous`) trả về đúng bài vừa nghe và hỗ trợ tải trước (prefetch) khớp 100% thứ tự trộn.
- **Sửa triệt để lỗi font chữ bị tàng hình trên Windows/Web**: Sửa lỗi ngoặc kép cắt cụt thuộc tính `style="..."` trong `renderStyledName` khiến cả 7 phông chữ tùy biến mất hiệu ứng màu gradient và biến mất trên Windows WebView2; chuẩn hoá `@font-face` (`font-weight: 100 900`) và đệm viền chống cắt nét chữ nghiêng/thư pháp.

### Có gì mới ở bản v1.2.38

- **Panel Admin Chủ Sở Hữu (khóa cứng bằng mã băm SHA-256 theo email Google, ẩn hoàn toàn với người dùng thường)**:
  - Chỉ hiển thị nút **`ADMIN`** ở thanh đầu tab Hồ sơ (Android & Windows/Web) khi đăng nhập đúng tài khoản Google chủ sở hữu.
  - Hỗ trợ **Mở khóa TẤT CẢ 1 chạm** (52 Khung AVT kể cả 10.000h Tối Thượng · 32 Hiệu ứng Thẻ · 15 Hiệu ứng Tên · 8 Phông chữ · 87 Danh hiệu + 999.999 Gem), mở lẻ theo nhóm, đeo nhanh bộ VIP và tự đồng bộ ngay lên Supabase Cloud giữa Android & PC.

### Có gì mới ở bản v1.2.37

- **Hoàn thiện 100% Remake AAA cho TOÀN BỘ 45/45 Khung AVT Nghệ Thuật & 31/31 Hiệu Ứng Thẻ Profile (Android & Windows/Web)**:
  - **Nâng cấp trọn bộ 35 Khung AVT còn lại thành chuyển động điểm nhấn thật (60fps)**:
    - *Cánh vỗ & uy lực*: `Long Vương Hoàng Kim`, `Chiến Thần Valkyrie`, `Mặt Trời Pharaoh`, `Thiên Sứ Bạch Ngọc`, `Phượng Hoàng Thái Dương`, `Siêu Cơ Giáp Vàng`.
    - *Vòng lửa / Thủy mặc / Sóng nước*: `Hỏa Ngục Tím`, `Nhật Thực Thủy Mặc`, `Thiên Hà Thanh Âm`, `Hoàng Hôn Retro 80s`, `Song Ngư Cẩm Lý`, `Khổng Lồ Dung Nham`, `Nhẫn Giả Bóng Tối`.
    - *Mây / Hoa / Biển / Rừng*: `Mây Trăng Bạc`, `Vỏ Sò Tiên Cá`, `Đèn Hoa Đăng Sen`, `Rừng Ngọc Tiên Tộc`.
    - *Pha lê / Tinh thể / Sủi bọt*: `Lăng Kính Vĩnh Cửu`, `Tiên Bướm Pha Lê`, `Soda Dâu Mùa Hè`, `Tinh Thể Thạch Anh`.
    - *Vũ trụ / Cơ khí / Đồng hồ / Huyền bí*: `Tinh Vân Vô Cực`, `Phi Hành Gia Ngân Hà`, `Nhật Thực Hắc Kim`, `Giáp Cơ Khí Neon`, `Máy Game Thùng 8-Bit`, `Lò Phản Ứng Độc`, `Vòng Thời Gian`, `Bánh Răng Hơi Nước`, `Đĩa Than Hoàng Kim`, `Ấn Phù Thủy Âm Nhạc`, `Lá Bài Tarot Huyền Bí`, `Băng Long Bắc Cực`, `Huyết Nguyệt Ma Giới`, `Hồng Gai Ma Cà Rồng`.
  - **Nâng cấp trọn bộ 25 Hiệu Ứng Thẻ Profile còn lại thành Canvas đa lớp AAA** (từ `Mưa Sao Băng Cực Quang`, `Dấu Chân Mèo Neon`, `Đèn Trời Thả Ước`, `Sóng Âm Equalizer`, `Bước Nhảy Không Gian`, `Lưới Laser 80s` có mặt trời hoàng hôn, `Cổ Ngữ Tarot`, `Radar Cơ Giáp HUD`, cho tới `Hào Quang Nhật Thực`...).
  - **Tối ưu hiệu năng PC 60fps**: Bổ sung viewport culling tự động bỏ qua các canvas nằm ngoài khung nhìn khi cuộn lưới 52 khung / 32 thẻ.

### Có gì mới ở bản v1.2.36

- **Khử sạch 100% viền đen xung quanh tán hoa anh đào (`card_vfx_sakura_tree.webp`)**: Tách lại nền từ ảnh gốc độ phân giải cao với thuật toán khử quầng tối + làm sạch viền alpha, giữ nguyên thân cây gỗ và cánh hoa sắc nét không còn mảng đen xung quanh trên mọi màu nền thẻ (Android & Windows/Web).

### Có gì mới ở bản v1.2.35

- **Sửa triệt để lỗi VFX AAA bị mờ nhạt & nhỏ trên cả Android và Windows PC**:
  - **Chuẩn hoá tỉ lệ DPI trên Android & Windows**: Toàn bộ cánh hoa anh đào, tàn lửa, tia sét rẽ nhánh, nhát chém Katana, tinh thể tuyết, sóng Ma Trận và Flex Burst giờ tự động nhân tỉ lệ theo mật độ màn hình (3× trên điện thoại, 1.25×–2× trên PC) thay vì vẽ pixel thô — sắc nét, đậm màu và sáng rõ y hệt bản Preview.
  - **Khung AVT AAA sắc nét không bị mờ ghép lưới & không cắt cạnh**:
    - Windows/Web: Ép độ phân giải canvas khung tối thiểu `288×288px` + khử hoàn toàn viền ghép tam giác khi biến dạng lưới, đồng thời tăng kích thước hiển thị khung trong Hồ sơ & Tùy chỉnh (`96–104px`).
    - Android: Cấp lề thở 8% (`requiredSize 1.22×`), đồng bộ tốc độ lửa cháy/sét giật khớp bản Preview và tăng kích thước khung (`82–94dp`).
  - **Cây Anh Đào giữ đúng tỉ lệ 16:9**: Neo góc phải-dưới không bị kéo dẹt trên thẻ ngang rộng của PC; thêm lớp hào quang nền riêng cho cả 6 Thẻ VFX AAA để luôn nổi bật trên mọi màu nền.
  - **Flex Profile bung trên cùng (Android)**: Đưa `ProfileFlexOverlay` lên lớp trên cùng mặt thẻ + nâng cấp tia sét rẽ nhánh thật ở Hồ sơ, Tùy chỉnh, Hồ sơ công khai và Cửa hàng.

### Có gì mới ở bản v1.2.34

- **Remake AAA 10 Khung AVT Chủ Lực — Chuyển Động Bộ Phận Thật 60fps (Android & Windows/Web)**:
  - **Tách riêng lõi khung kim loại đứng yên & lớp lửa cháy sóng**: Khung `Quỷ Vực Thẳm` (giữ nguyên 2 sừng cứng theo đa giác chuẩn 7 điểm), `Lửa Địa Ngục`, `Tử Thần Bóng Đêm` có hàm dưới đầu lâu há-đóng theo bản lề dưới hàm răng trên, lộ họng lửa rực cháy & mắt sáng bùng theo nhịp gầm.
  - **Biến dạng lưới đàn hồi mượt (Live2D-style `drawBitmapMesh` trên Android / Affine Mesh trên Windows)**: `Hàm Cá Mập` đớp sập cơ khí không hở khớp + chớp thép; `Lôi Thần` rung 2 cánh giáp phóng sét rẽ nhánh; `Mèo Cyber` giật vẩy 2 tai độc lập + đèn loa EQ nhảy nhịp; `Hồ Ly Tuyết` thở nhún + mắt sáng lam; `Kiếm Khách Ronin` vung nhát chém + trăng máu; `Đền Anh Đào` đung đưa 2 tua rua vàng + rụng cánh hoa 3D; `Vĩnh Hằng 10.000h` giữ trọn bộ cánh 3D & vòng thiên thần.
- **6 Hiệu Ứng Thẻ Profile VFX AAA Chuẩn Discord Nitro**:
  - **Cây Anh Đào Rụng Hoa (`CARD_SAKURA_STORM`)**: Bổ sung cây anh đào vẽ tay đung đưa theo gió ở góc phải thẻ, rụng 24 cánh hoa 3D có khía trực tiếp từ tán hoa.
  - Nâng cấp đa lớp có ánh sáng cộng hưởng (`BlendMode.Plus` / `lighter`) cho `Hỏa Ngục Rực Cháy`, `Bão Sấm Tối Thượng`, `Nhát Chém Katana`, `Bão Tuyết Cổ Đại` và `Ma Trận Cơ Giáp HUD`.
- **Flex Profile Điện Ảnh + Giao Diện Tùy Chỉnh 3 Tab Gọn Sạch**:
  - Khi mở Hồ sơ hoặc đổi đồ, thẻ VIP có hiệu ứng **rung va chạm Impact Shake** + chớp sáng mở màn + sóng xung kích toàn thẻ.
  - Gom gọn màn **Tùy chỉnh Hồ sơ** từ 6 tab cuộn ngang thành **3 tab chính** (`Khung & Thẻ` lưới 2 cột có huy hiệu `AAA` · `Tên & Danh hiệu` · `Hồ sơ & Màu`) kèm thẻ xem trước ghim sẵn & nút **`▶ Thử Flex`** 1 chạm.
