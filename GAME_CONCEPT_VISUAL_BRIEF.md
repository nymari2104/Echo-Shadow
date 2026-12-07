# Echo Shadow — Tóm Tắt Concept Game & Định Hướng Brainstorm Visual (Neon Noir)

Tài liệu này tổng hợp đầy đủ cốt lõi gameplay, hệ thống cơ chế, toàn bộ thực thể trên bản đồ và định hướng thẩm mỹ **Tối giản hình học phát sáng (Neon Noir)** của **Echo Shadow** (*Echo: Your Shadow Is Late*) nhằm phục vụ quá trình brainstorm và thiết kế visual.

---

## 1. Tổng Quan Concept & Cốt Lõi Gameplay

### Định vị trò chơi
- **Tên game**: **Echo Shadow** (*Echo: Your Shadow Is Late*)
- **Thể loại**: Giải đố theo lượt 2D mặt cắt ngang (2D Side-View Turn-Based Time-Paradox Puzzle), chơi trên màn hình ngang (Landscape).
- **Câu hỏi trung tâm (Core Hook)**: *Mọi nước đi của bạn trong quá khứ sẽ được Cái Bóng lặp lại chính xác sau độ trễ `K` bước — nhưng nếu bạn làm thay đổi địa hình trước khi Bóng đi tới, cùng một chuỗi lệnh cũ sẽ bẻ lái Cái Bóng sang một quỹ đạo hoàn toàn khác.*
- **Cảm xúc chủ đạo**: Tĩnh lặng, tập trung, căng não về nhịp thời gian (timing) và vỡ òa khoảnh khắc *"À há!"* khi bẻ cong quỹ đạo quá khứ.

### Vòng lặp lượt đi & Luật chơi cốt lõi

```text
┌───────────────────────────────────────────────────────────────────────────┐
│                     VÒNG LẶP 2 PHA CỦA MỖI MÀN CHƠI                       │
├───────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  [PHA 1: GHI HÌNH — Bước 1 → K]                                           │
│   Người chơi di chuyển (← → ↑ ↓)                                          │
│     ├─ Ghi lại chính xác chuỗi K hướng lệnh vào dãy ô nhớ phía trên       │
│     ├─ Địa hình phản ứng tức thì (rơi tự do, bật/tắt cầu, dịch chuyển)    │
│     └─ Chưa có Cái Bóng xuất hiện trên bản đồ                             │
│                              │                                            │
│                              ▼ (Sau bước thứ K)                           │
│  [PHA 2: ĐỒNG HÀNH & ĐỘT BIẾN QUỸ ĐẠO — Bước K+1 → 2K+]                   │
│   Cái Bóng xuất hiện tại Điểm Xuất Phát và chạy lại đúng K hướng đã lưu   │
│     ├─ Người & Bóng di chuyển ĐỒNG THỜI trong cùng 1 lượt                 │
│     ├─ Người đạp công tắc làm biến đổi sàn/cầu/cổng ngay dưới chân Bóng   │
│     ├─ Bóng bị "đột biến quỹ đạo": đổi tầng, đổi cầu, lọt vào cổng ẩn     │
│     └─ Bóng kích hoạt công tắc ở vùng biệt lập mở đường về Đích cho Người │
│                                                                           │
│  [ĐIỀU KIỆN KẾT THÚC]                                                     │
│   • THẮNG: Người chơi đứng lên Cột Đích (không thể thắng 1 mình nếu chưa  │
│            có Bóng hỗ trợ công tắc).                                      │
│   • THUA : (1) Rơi xuống vực thẳm (Y < 0)                                 │
│            (2) Nghịch lý va chạm — Người và Bóng trùng ô hoặc đổi chỗ     │
│                ngược chiều nhau trong cùng 1 lượt.                        │
└───────────────────────────────────────────────────────────────────────────┘
```

### Cấu trúc nội dung hiện tại (40 màn — 2 Thế giới)

| Thế giới | Số màn | Chiều cao tháp | Cơ chế đặc trưng & Bản sắc thiết kế |
| :--- | :---: | :---: | :--- |
| **World 1: KHỞI NGUYÊN (`W1`)** | 20 màn (`1-1` → `1-20`) | 2–5 tầng | Làm quen luật trễ `K` bước, thang dài xuyên tầng, cầu ẩn 1 kênh (Cam), trọng lực rơi tự do và các màn **Đột biến quỹ đạo** (bắc cầu giữ Bóng trên tầng cao, rút ván thả Bóng vào lồng công tắc kín, triệt tiêu lệnh leo thang). |
| **World 2: DỊCH CHUYỂN (`W2`)** | 20 màn (`2-1` → `2-20`) | 3–6 tầng | Bỏ hoàn toàn mũi tên chỉ đường; xuất phát tại **ngã ba/ngã tư đa hướng**; bổ sung **Cổng Dịch Chuyển 2 chiều (`A ↔ B`, 2–3 cặp/màn)**, **Cổng Ẩn** nằm trên cầu tắt/mở, **Thang Phân Đoạn** ngắt tầng, các nhánh thang/cổng bẫy ngụy trang, và **Công tắc 2 kênh Cam–Hồng (1-Tick Fly-By)** nơi Bóng chỉ lướt qua 1 nhịp để mở chuỗi cầu nối tiếp. |

---

## 2. Danh Sách Toàn Bộ Đối Tượng Cần Thiết Kế Hình Ảnh

Mọi màn chơi trong game đều được lắp ghép từ **12 nhóm đối tượng trực quan**. Vì đây là game giải đố đọc trạng thái theo từng lượt, **hình dáng (silhouette) + màu sắc + độ phát sáng** của từng đối tượng phải giúp người chơi phân biệt ngay lập tức mà không cần đọc chữ.

| Nhóm | Đối tượng | Vai trò gameplay | Trạng thái cần phân biệt về mặt hình ảnh | Gợi ý tạo hình Neon Noir |
| :--- | :--- | :--- | :--- | :--- |
| **Nhân vật** | **Người chơi (Player)** | Thực thể hiện tại do người chơi điều khiển | Đứng yên, Đang trượt/rơi, Vừa dịch chuyển, Về Đích, Bị Nghịch lý | Khối hình học lõi trắng phát sáng Cyan rực, viền sắc nét, có quầng hào quang mềm và đuôi vệt sáng mảnh khi di chuyển. |
| **Nhân vật** | **Cái Bóng (Echo Shadow)** | Thực thể quá khứ lặp lại K bước của Người | Chưa sinh ra, Đang tái diễn bước `i/K`, Đã dừng sau bước `K`, Va chạm Nghịch lý | Khối tối đặc (Obsidian / Midnight Ink) cùng tỷ lệ với Người nhưng có viền sáng Tím/Xám lạnh, hiệu ứng bóng ma mờ hoặc hạt nhiễu thời gian tách biệt hoàn toàn khỏi Người. |
| **Mốc chuẩn** | **Bệ Xuất Phát (Start)** | Nơi Người bắt đầu và Bóng tái sinh ở bước `K+1` | Bình thường vs Chuẩn bị sinh Bóng (ở bước `K`) | Tấm sàn ánh xanh lam phát sáng mặt trên; khi sắp đến bước `K+1`, có vòng gợn sóng báo hiệu Bóng sắp xuất hiện tại đây. |
| **Mốc chuẩn** | **Cột Đích (Goal)** | Đích đến hoàn thành màn chơi | Chờ kích hoạt vs Chạm Đích (bùng sáng) | Cột/Lăng trụ thẳng đứng màu Xanh Ngọc Lục phát quang nhẹ, tạo điểm hút thị giác rõ ràng nhất ở cuối bản đồ. |
| **Kiến trúc** | **Sàn Vĩnh Cửu (Road)** | Nền tảng cố định đi lại được | 1 trạng thái ổn định | Phiến kiến trúc tối giản sáng mặt trên, phần thân dưới chìm bóng tối tạo cảm giác tầng tháp lơ lửng giữa đêm. |
| **Kiến trúc** | **Thang Leo (Ladder)** | Cho phép đi Lên/Xuống; World 2 dùng **Thang Phân Đoạn** ngắt theo từng tầng | Thang nối liền vs Điểm cắt đầu/cuối của từng đoạn thang | Thanh ray song song và bậc ngang mảnh ánh kim lạnh; cần nhấn rõ chốt neo ở đầu trên và chân dưới để người chơi thấy ngay thang dừng ở tầng nào. |
| **Cơ chế Kênh 1** | **Công tắc Cam (Primary Plate)** | Kích hoạt toàn bộ Cầu Ẩn kênh Cam | Nhả (nổi nhẹ) vs Bị đè (lún xuống & phát sáng mạnh) | Nút áp suất thấp gắn trên mặt sàn, ánh Cam Hổ Phách; khi bị đè phát xung viền lan nhẹ sang các cầu cùng kênh. |
| **Cơ chế Kênh 1** | **Cầu Ẩn Cam (Primary Bridge)** | Trở thành sàn cứng khi Công tắc Cam bị đè; tắt đi thì rơi xuyên qua | **Tắt** (rỗng, nét đứt mờ) vs **Bật** (đặc, sáng rực) | Khi tắt: khung lưới/hologram đứt nét mờ tối để rõ là "không đứng được". Khi bật: khối năng lượng Cam đặc, sắc cạnh, tương phản hoàn toàn với trạng thái tắt. |
| **Cơ chế Kênh 2** | **Công tắc & Cầu Ẩn Hồng (Secondary)** | Kênh độc lập thứ 2 ở World 2 (tạo nhịp lướt sóng 2 màu Cam–Hồng) | Tắt vs Bật, phân biệt rõ với Kênh Cam | Tông Hồng Neon (Magenta) kết hợp khác biệt họa tiết nhỏ (ví dụ chấm/gạch chéo năng lượng khác Kênh Cam) để đọc nhanh nhịp 2 kênh liên tiếp. |
| **Dịch chuyển** | **Cổng Dịch Chuyển 2 Chiều (`A ↔ B`)** | Bước hoặc rơi vào cổng A sẽ xuất hiện tức thì tại cổng B (và ngược lại) | 3 cặp màu riêng biệt: **#1 Tím**, **#2 Xanh Ngọc**, **#3 Vàng Gold**; kèm ký hiệu nhận diện cặp (`1 / 2 / 3` chấm) | Vòng năng lượng đồng tâm lơ lửng phía trên mặt sàn kèm lõi sáng và ký hiệu chấm số cặp bên dưới để không phụ thuộc 100% vào màu sắc. |
| **Dịch chuyển** | **Cổng Ẩn (Phantom Portal)** | Cổng đặt trên Cầu Ẩn — chỉ hoạt động khi Cầu Ẩn đó đang Bật | **Ngủ/Tắt** (mờ đứt nét, không dịch chuyển) vs **Thức/Bật** (vòng sáng đầy đủ) | Khi cầu dưới tắt, cả vòng cổng hạ độ sáng/nhòe mờ rõ rệt để người chơi hiểu: bước vào lúc này sẽ rơi xuyên qua chứ chưa dịch chuyển. |
| **Dịch chuyển** | **Tia Liên Kết Cổng (Quantum Link)** | Giúp mắt nối cặp cổng A ↔ B trên bản đồ 5–6 tầng mà không làm rối kiến trúc | Đường mảnh mờ mặc định; sáng lóe lên khoảnh khắc vừa dịch chuyển | Sợi chỉ đứt nét siêu mảnh (opacity thấp) cùng màu cặp cổng chạy dưới lớp sàn để lần ra cặp cổng nhanh mà không che khuất thang hay công tắc. |

---

## 3. Định Hướng Nghệ Thuật: Tối Giản Hình Học Phát Sáng (Neon Noir)

### Triết lý thị giác cốt lõi: *"Signal-First Neon Noir"*
Trong một game giải đố 5–6 tầng nhiều thang, nhiều cầu ẩn và 3 cặp cổng dịch chuyển, **đẹp phải đi đôi với đọc bản đồ trong 1 giây**. Neon Noir rất hợp với Echo Shadow vì nền đêm sâu đóng vai trò "khoảng lặng thị giác", đẩy toàn bộ các tín hiệu gameplay phát sáng nổi bật lên phía trước.

### Hệ thống phân tầng màu sắc & ánh sáng

```text
LỚP 4 — TÍN HIỆU TƯƠNG TÁC & NHÂN VẬT (Độ sáng & bão hòa cao nhất)
  • Player (Hiện tại) : Electric Cyan      (#00F0FF) + Lõi trắng (#E0FFFF)
  • Shadow (Quá khứ)  : Obsidian Noir      (#181D2E) + Viền Tím/Xám khói (#9D4EDD / #4B5B82)
  • Goal (Đích)       : Emerald Beacon     (#06D6A0)
  • Kênh 1 / Kênh 2   : Amber Orange (#FF7A00)  |  Neon Magenta (#FF2EC4)
  • Cổng #1 / #2 / #3 : Violet (#B366FF) | Teal (#14F1C6) | Solar Gold (#FBBF24)
  • Nhịp bước / Lỗi   : Paradox Crimson    (#FF477E)

LỚP 3 — KIẾN TRÚC SÀN & THANG (Trung tính sáng lạnh, không tranh màu cơ chế)
  • Mặt sàn vĩnh cửu  : Crisp Frost White  (#EBEFF5) + Đế xám đá (#64748B)
  • Thang leo         : Steel Mist         (#A5B8D4)

LỚP 2 — KHÔNG GIAN HẬU CẢNH (Chiều sâu Noir, độ tương phản cực thấp)
  • Nền chính         : Deep Midnight Navy (#0E1126 → #1A1D35 gradient nhẹ)
  • Họa tiết nền      : Bóng tháp mờ xa xăm / lưới tọa độ cực mảnh (opacity 4–8%)

LỚP 1 — CHỮ & HUD (Sắc nét, kỹ thuật)
  • Display / Tên màn : Space Grotesk (hình học hiện đại, thoáng chữ)
  • Số bước / Ký hiệu : JetBrains Mono (kỹ thuật, căn đều nhịp bước 1..K)
```

### Bản sắc phân hóa 2 Thế giới (World Identity)
- **World 1 — KHỞI NGUYÊN**: Không khí *Noir Kiến Trúc Tĩnh Lặng* — tông nền xanh đen sâu lạnh, điểm nhấn chủ đạo là ánh sáng Trắng – Lam (Cyan) – Cam Hổ Phách. Cảm giác như một tòa tháp đồng hồ bỏ hoang nơi thời gian bị đóng băng.
- **World 2 — DỊCH CHUYỂN**: Không khí *Noir Lượng Tử Huyền Ảo* — giữ nguyên độ sạch tối giản nhưng nền hơi ngả tím đêm sâu hơn, ánh sáng đa sắc Tím – Xanh Ngọc – Vàng Gold từ các cổng dịch chuyển và nhịp chớp 2 màu Cam – Hồng tạo cảm giác không gian bị gấp khúc.

### 3 Hướng biến thể trong phong cách Neon Noir

| Biến thể | Đặc trưng tạo hình | Điểm mạnh | Lưu ý khi áp dụng |
| :--- | :--- | :--- | :--- |
| **Hướng A: Architectural Noir** *(Gợi ý ưu tiên)* | Khối phẳng có vát cạnh sáng mặt trên (top bevel), bóng đổ mềm phía dưới sàn, ánh bloom nhẹ tinh tế kiểu *Monument Valley bản đêm*. | Cực kỳ sạch, đọc bản đồ 6 tầng rất nhanh, sang trọng và bền mắt khi chơi lâu. | Cần tinh chỉnh độ dày vát cạnh để tầng sàn không bị quá nặng. |
| **Hướng B: Glass & Prism Pulse** | Sàn và nhân vật mang chất liệu kính mờ bán trong suốt, lõi neon phát sáng bên trong, tia kết nối cầu/cổng sắc nét kiểu *Tron / Transistor*. | Hiệu ứng cổng dịch chuyển và cầu ẩn bật/tắt cực kỳ bắt mắt, đậm chất lượng tử. | Phải tiết chế độ chói (glow) để tránh mỏi mắt ở màn nhiều cổng. |
| **Hướng C: Ink & Ember Minimal** | Tương phản cực đoan giữa đen mực sâu, nét viền mảnh như tranh khắc và những đốm sáng nhỏ cô đọng (nhân vật, công tắc, cổng) kèm bụi sáng trôi chậm. | Đậm chất nghệ thuật indie điện ảnh, bầu không khí bí ẩn và giàu cảm xúc. | Cần đảm bảo khung cầu tắt và chốt thang phân đoạn đủ rõ nét. |

---

## 4. Bố Cục HUD, Điều Khiển & Hiệu Ứng Phản Hồi (VFX / Game Feel)

### Bố cục màn hình chơi (Landscape 16:9 / Toàn màn hình Edge-to-Edge)

```text
┌─────────────────────────────────────────────────────────────────────────────┐
│                                                                             │
│                  [→][→][↑][↓][→][→][ ][ ]           [💡] [↩] [↻] [☰]       │
│               ◀ [W2] Màn 15/20 • Bóng đang copy 4/8 ▶                       │
│                                                                             │
│                                                                             │
│                       ┌───────────────────────────────┐                     │
│                       │                               │                     │
│                       │     SÂN CHƠI LƯỚI 2D          │                     │
│                       │     (Tự động căn giữa &       │                     │
│    ┌───┐              │      co giãn theo 2–6 tầng,   │                     │
│    │ ▲ │              │      chừa lề an toàn không    │                     │
│ ┌──┴───┴──┐           │      chồng lên D-Pad & HUD)   │                     │
│ │ ◀     ▶ │           │                               │                     │
│ └──┬───┬──┘           └───────────────────────────────┘                     │
│    │ ▼ │                                                                    │
│    └───┘                                                                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

- **Thanh nhịp bước trên-giữa (Timeline Bar)**:
  - Gồm `K` ô vuông xếp hàng ngang: khi đang **Ghi hình**, từng ô sáng đỏ dần kèm mũi tên hướng đã đi; khi sang **Pha Bóng chạy**, khung viền trắng sáng rực trượt qua từng ô `1..K` để người chơi nhìn thấy ngay *lượt tiếp theo Bóng sắp thực hiện lệnh nào*.
  - Dòng phụ ngay dưới hiển thị huy hiệu World (`W1` Lam / `W2` Vàng), tên màn, trạng thái ngắn gọn và 2 mũi tên chuyển màn nhanh.
- **Cụm công cụ trên-phải**: 4 nút vuông gọn gàng (Gợi ý lời giải, Hoàn tác 1 bước `Undo`, Chơi lại tức thì `Restart`, Menu chọn World/Màn & JSON Level Editor).
- **Điều khiển**: D-Pad 4 hướng mờ tinh tế ở góc dưới-trái **song song** với thao tác vuốt trực tiếp (Swipe) trên vùng sân chơi, chạm nhạy không độ trễ.

### Hệ thống Hiệu ứng Phản hồi Trực quan (VFX & Motion)

1. **Chuyển động theo nhịp lò xo (Crisp Spring Motion)**: Người và Bóng trượt nhanh, dứt khoát giữa các ô lưới, kèm vệt sáng mờ ngắn giúp mắt theo kịp khi cả 2 di chuyển cùng lúc.
2. **Khoảnh khắc Bóng ra đời (Bước `K → K+1`)**: Vòng sóng thời gian màu tím/lam co tụ vào Bệ Xuất Phát, đồng thời ô đầu tiên trên Timeline Bar chớp sáng.
3. **Liên kết Công tắc → Cầu Ẩn**: Khi Người hoặc Bóng vừa đạp lên công tắc Cam/Hồng, các ô Cầu Ẩn cùng kênh lập tức sáng đặc với hiệu ứng quét viền (flash pulse); khi nhả ra, cầu tan thành khung nét đứt.
4. **Dịch chuyển Cổng (`A ↔ B`)**: Khi thực thể chạm cổng A, cổng A thu sáng lại, tia liên kết giữa A và B lóe sáng trong tích tắc (~150ms), và cổng B nở vòng gợn sóng đẩy thực thể xuất hiện ra.
5. **Trạng thái Rơi tự do & Nghịch lý**:
   - Rơi xuống vực: khối nhân vật mờ dần theo chiều rơi kèm rung nhẹ.
   - Va chạm Nghịch lý (Paradox Collision): hiệu ứng chớp tách sắc (chromatic glitch / xung đỏ Crimson) ngay tại điểm giao cắt giữa Người và Bóng trước khi hiện bảng Thử lại / Hoàn tác nhanh.
6. **Chiến thắng (Victory)**: Cột Đích bùng cột sáng dọc lên không trung, toàn bộ bản đồ dịu sáng làm nổi bật thông điệp hoàn thành màn và nút sang màn kế tiếp.

---

## 5. Các Câu Hỏi Gợi Mở Cho Phiên Brainstorm Visual

1. **Hình tượng nhân vật (Player vs Shadow)**: Giữ dạng **khối hình học trừu tượng phát sáng** hay nâng cấp thành **nhân vật biểu tượng tối giản** (hình bóng người đội mũ trùm, chiếc khăn sáng bay theo hướng di chuyển, hoặc mắt phát sáng)?
2. **Chất liệu kiến trúc tháp**: Các tầng sàn nên là **thanh ánh sáng lơ lửng hoàn toàn** hay có **cột trụ / bóng kiến trúc chìm vào nền tối** để tạo cảm giác độ cao 5–6 tầng?
3. **Độ nổi của Dây Liên Kết Cổng Dịch Chuyển**: Nên để dây đứt nét mờ hiện liên tục để đọc nhanh cặp cổng, hay chỉ hiện khi chạm/giữ vào cổng và lóe lên lúc dịch chuyển?
4. **Hậu cảnh (Background Atmosphere)**: Giữ nền đêm gradient trơn tuyệt đối để tối đa hóa sự tập trung, hay thêm lớp chiều sâu nhẹ (lưới tọa độ cực mờ, bụi ánh sáng trôi chậm, hoặc hình bóng đồng hồ/tháp cổ mờ ở xa)?
