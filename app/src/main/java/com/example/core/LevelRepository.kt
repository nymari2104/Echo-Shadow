package com.example.core

/**
 * Data-driven repository of 20 handcrafted, mathematically verified puzzle levels for
 * "Echo: Your Shadow Is Late" (K = 4..8, across 2 to 5 floors!).
 *
 * Progression Structure:
 * - Levels 1..5 (Easy / Warm-up Tier): Core mechanics, multi-floor loops, Quantum Ladder Lock, Controlled Collapse, Three-Ladder Weave.
 * - Levels 6..10 (Mid Tier — Zero Oscillation Slack): Dead-End Pulse, Sky Bridge Mutation, Floor-Shift Elevator, Vault Rug-Pull, Ghost Ladder Desync.
 * - Levels 11..15 (Hard Tier — Zero Slack & 3-Floor Mutations): Bootstrap Paradox Ladder, Subterranean Intercept, Chain-Reaction Paradox, Overhang Tunnel Drop, The Grandmaster Paradox.
 * - Levels 16..20 (Extreme Skyscraper Tier — 4-Floor & 5-Floor Towers, Zero Slack):
 *   * Level 16 (K=7, 4 Floors Y=0..6): Four-Story Escalator (Double Floor-Shift across two ladders X=2 and X=4 up to the 4th-floor Penthouse!)
 *   * Level 17 (K=7, 4 Floors Y=0..6): Skyscraper Cascade (Start on 4th-floor Penthouse (0,6); Player falls 2 floors to Y=2 -> Y=0 -> Y=2, while Shadow crosses Penthouse Y=6 -> Y=4 Skybridge -> Y=6 Right Penthouse!)
 *   * Level 18 (K=8, 4 Floors Y=0..6): Quad-Floor Inverted Relay (Start in middle (2,2), go LEFT, climb 2 floors at X=0 and fall 2 floors back to Y=0, then lift Shadow to 4th-floor Penthouse and rug-pull into 3rd-floor Vault (4,4)!)
 *   * Level 19 (K=8, 5 Floors Y=0..8): Five-Story Babel (5-floor express ladder X=1 skips Y=6 when OFF so Player reaches 5th-floor summit Y=8, then Player materializes (1,6) to catch Shadow on Floor 4 -> Floor 3 gap -> Floor 2 Vault!)
 *   * Level 20 (K=8, 5 Floors Y=0..8): Apex of Eternity (Start in center of Floor 3 (2,4), plunge 2 floors to Y=0, climb 2 floors at X=0 and plunge back to Y=0, then guide Shadow across the 5th-floor summit Y=8 and drop into 4th-floor Sky Vault (4,6)!)
 */
object LevelRepository {

    const val TOTAL_LEVELS: Int = 40

    val worlds: List<WorldInfo> = listOf(
        WorldInfo(
            id = 1,
            code = "W1",
            name = "WORLD 1: KHỞI NGUYÊN",
            subtitle = "20 màn • Thang, Cầu Ẩn & Đột Biến Lộ Trình (2–5 Tầng)",
            mechanicNote = "Cơ chế gốc: Ghi lại K bước để Cái Bóng lặp lại, phối hợp công tắc mở cầu và đột biến quỹ đạo."
        ),
        WorldInfo(
            id = 2,
            code = "W2",
            name = "WORLD 2: DỊCH CHUYỂN",
            subtitle = "20 màn • Cổng Dịch Chuyển Đa Cặp & Lướt Sóng 2 Kênh (3–6 Tầng)",
            mechanicNote = "Cổng Dịch Chuyển 2 Chiều (A ↔ B) kết nối xuyên tầng; xuất phát từ ngã ba đa hướng, kết hợp Thang Phân Đoạn & Công Tắc 2 Màu Cam–Hồng!"
        )
    )

    val world1Levels: List<LevelData> = listOf(
        // LEVEL 1 (K = 4): Multi-ladder 2-floor warm-up (11 moves)
        LevelData(
            id = 1,
            name = "Two-Floor Sync",
            subtitle = "Màn 1 (2 Tầng): Khởi động 2 tầng (K = 4)",
            tutorialHint = "Gợi ý: Chọn đúng cột thang để bước thứ 4 của bạn dừng trên công tắc (3, 0).",
            shadowMaxSteps = 4,
            start = GridCoord(0, 2),
            goal = GridCoord(8, 0),
            roads = listOf(
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0),
                GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(8, 0)
            ),
            ladders = listOf(1, 2),
            pressurePlates = listOf(GridCoord(3, 0)),
            inactiveRoads = listOf(GridCoord(7, 0))
        ),

        // LEVEL 2 (K = 6): Double Trapdoor Tower (3 Floors)
        LevelData(
            id = 2,
            name = "Double Trapdoor Tower",
            subtitle = "Màn 2 (3 Tầng): Tháp hai tầng hố sập (K = 6)",
            tutorialHint = "Gợi ý: Rơi qua 2 cầu ẩn (2, 4) và (3, 2) xuống tầng 0 (hoặc tụt thang X=0) để bước thứ 6 dừng tại công tắc (2, 0), sau đó leo cột thang X=0 lên mái nhà!",
            shadowMaxSteps = 6,
            start = GridCoord(0, 4),
            goal = GridCoord(4, 4),
            roads = listOf(
                GridCoord(0, 4), GridCoord(1, 4), GridCoord(3, 4), GridCoord(4, 4),
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(2, 2), GridCoord(4, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0)
            ),
            ladders = listOf(0),
            pressurePlates = listOf(GridCoord(2, 0)),
            inactiveRoads = listOf(GridCoord(2, 4), GridCoord(3, 2))
        ),

        // LEVEL 3 (K = 5): Quantum Ladder Lock (2 Floors)
        LevelData(
            id = 3,
            name = "Quantum Ladder Lock",
            subtitle = "Màn 3 (2 Tầng): Đỉnh thang biến hình (K = 5)",
            tutorialHint = "Gợi ý: Ô (5, 2) vừa là hố rơi xuống công tắc (5, 0) ở bước 5, vừa là đỉnh thang vững chắc ở bước 6 nhờ Bóng chạm công tắc phụ (2, 0) ở bước 1!",
            shadowMaxSteps = 5,
            start = GridCoord(3, 0),
            goal = GridCoord(9, 2),
            roads = listOf(
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(9, 2)
            ),
            ladders = listOf(2, 5),
            pressurePlates = listOf(GridCoord(2, 0), GridCoord(5, 0)),
            inactiveRoads = listOf(GridCoord(5, 2), GridCoord(8, 2))
        ),

        // LEVEL 4 (K = 5): Controlled Collapse (2 Floors)
        LevelData(
            id = 4,
            name = "Controlled Collapse",
            subtitle = "Màn 4 (2 Tầng): Bật cầu vượt vực, Tắt cầu hạ cánh (K = 5)",
            tutorialHint = "Gợi ý: Dưới (4, 2) là vực thẳm nhưng dưới (5, 2) là đảo Đích! Hãy chạm công tắc (0, 0) ở bước 3 rồi bước ra ngay ở bước 4 để Bóng bật cầu ở lượt 8 và tắt cầu ở lượt 9!",
            shadowMaxSteps = 5,
            start = GridCoord(3, 0),
            goal = GridCoord(6, 0),
            roads = listOf(
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0),
                GridCoord(5, 0), GridCoord(6, 0),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2)
            ),
            ladders = listOf(1),
            pressurePlates = listOf(GridCoord(0, 0)),
            inactiveRoads = listOf(GridCoord(4, 2), GridCoord(5, 2))
        ),

        // LEVEL 5 (K = 6): Three-Ladder Weave (2 Floors)
        LevelData(
            id = 5,
            name = "Three-Ladder Weave",
            subtitle = "Màn 5 (2 Tầng): Mê cung 3 cột thang (K = 6)",
            tutorialHint = "Gợi ý: Canh nhịp qua các cột thang để bước thứ 6 của bạn dừng trên công tắc (1, 2) mà không va chạm với Bóng khi tiến về đích.",
            shadowMaxSteps = 6,
            start = GridCoord(2, 0),
            goal = GridCoord(7, 2),
            roads = listOf(
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0),
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(7, 2)
            ),
            ladders = listOf(0, 2, 4),
            pressurePlates = listOf(GridCoord(1, 2)),
            inactiveRoads = listOf(GridCoord(6, 2))
        ),

        // LEVEL 6 (K = 4): Dead-End Pulse (2 Floors — Zero Slack)
        LevelData(
            id = 6,
            name = "Dead-End Pulse",
            subtitle = "Màn 6 (2 Tầng): Xung điện ngõ cụt — Cấm dừng cuối lượt (K = 4)",
            tutorialHint = "Gợi ý: Nếu bạn kết thúc bước 4 ở công tắc ngõ cụt (1, 0), ở bước 5 khi rút ra tại (2, 0) bạn chắc chắn sẽ đâm sầm vào Bóng vừa bước từ (3, 0) sang! Hãy chạm (1, 0) ở bước 2 rồi rút ngay lên thang X=2!",
            shadowMaxSteps = 4,
            start = GridCoord(3, 0),
            goal = GridCoord(5, 2),
            roads = listOf(
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(5, 2)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(1, 0)),
            inactiveRoads = listOf(GridCoord(4, 2))
        ),

        // LEVEL 7 (K = 5): Sky Bridge Mutation (2 Floors — Zero Slack)
        LevelData(
            id = 7,
            name = "Sky Bridge Mutation",
            subtitle = "Màn 7 (Đột Biến 1 - 2 Tầng): Bắc cầu cho Bóng đi đường trên (K = 5)",
            tutorialHint = "Gợi ý: Màn này KHÔNG có thang lên đảo trên (5, 2)! Lúc bạn đi 5 bước sang phải, bạn rơi qua (2, 2) xuống đất. Nhưng nếu ở bước 7 bạn đứng vào công tắc dưới (7, 0), Bóng sẽ KHÔNG rơi mà đi thẳng qua cầu (2, 2) tới công tắc trên trời (5, 2)!",
            shadowMaxSteps = 5,
            start = GridCoord(0, 2),
            goal = GridCoord(9, 0),
            roads = listOf(
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0),
                GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(9, 0)
            ),
            ladders = emptyList(),
            pressurePlates = listOf(GridCoord(7, 0), GridCoord(5, 2)),
            inactiveRoads = listOf(GridCoord(2, 2), GridCoord(8, 0))
        ),

        // LEVEL 8 (K = 5): Floor-Shift Elevator (3 Floors — Zero Slack)
        LevelData(
            id = 8,
            name = "Floor-Shift Elevator",
            subtitle = "Màn 8 (Đột Biến 2 - 3 Tầng): Mình lên tầng 2, Bóng vọt lên tầng 3! (K = 5)",
            tutorialHint = "Gợi ý: Công tắc trên mái nhà (4, 4) cách vạch xuất phát 6 bước nếu bị rơi xuống tầng 0 ở ô (1, 2). Hãy dùng công tắc tầng giữa (3, 2) ở bước 6 để nâng đỡ Bóng đi thẳng ở tầng 2 — khi đó lệnh LÊN thang X=2 sẽ đẩy Bóng vọt lên tận tầng mái!",
            shadowMaxSteps = 5,
            start = GridCoord(0, 2),
            goal = GridCoord(6, 2),
            roads = listOf(
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4),
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(6, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(3, 2), GridCoord(4, 4)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(5, 2))
        ),

        // LEVEL 9 (K = 5): Vault Rug-Pull (3 Floors — Zero Slack)
        LevelData(
            id = 9,
            name = "Vault Rug-Pull",
            subtitle = "Màn 9 (Đột Biến 3 - 3 Tầng): Rút ván thả Bóng vào lồng kín (K = 5)",
            tutorialHint = "Gợi ý: Công tắc (4, 2) nằm lơ lửng giữa không trung không có đường vào! Hãy dẫn Bóng lên đứng trên cầu ẩn mái nhà (4, 4) ở bước 10, rồi bước RA KHỎI công tắc (3, 0) ở bước 11 để rút ván dưới chân Bóng, thả Bóng rơi thẳng vào lồng (4, 2)!",
            shadowMaxSteps = 5,
            start = GridCoord(0, 2),
            goal = GridCoord(7, 0),
            roads = listOf(
                GridCoord(2, 4), GridCoord(3, 4),
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(4, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(7, 0)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(3, 0), GridCoord(4, 2)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(4, 4), GridCoord(6, 0))
        ),

        // LEVEL 10 (K = 6): Ghost Ladder Desync (2 Floors — Zero Slack)
        LevelData(
            id = 10,
            name = "Ghost Ladder Desync",
            subtitle = "Màn 10 (Đột Biến 4 - 2 Tầng): Triệt tiêu lệnh leo thang (K = 6)",
            tutorialHint = "Gợi ý: Dưới đất có vực ở (3, 0) buộc bạn phải leo thang X=2 ở bước 3. Khi Bóng đi ở tầng 2 nhờ bạn giữ công tắc (6, 0), lệnh LÊN ở bước 3 sẽ bị triệt tiêu tại đỉnh thang (2, 2), giúp Bóng đi thẳng qua cầu (4, 2) tới công tắc (5, 2)!",
            shadowMaxSteps = 6,
            start = GridCoord(0, 2),
            goal = GridCoord(8, 0),
            roads = listOf(
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(5, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(8, 0)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(6, 0), GridCoord(5, 2)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(4, 2), GridCoord(7, 0))
        ),

        // LEVEL 11 (K = 6): Bootstrap Paradox Ladder (2 Floors — Zero Slack)
        LevelData(
            id = 11,
            name = "Bootstrap Paradox Ladder",
            subtitle = "Màn 11 (Đột Biến 5 - 2 Tầng): Cầu thang tự sập (K = 6)",
            tutorialHint = "Gợi ý: Khi bạn đứng ở công tắc chân thang (2, 0) và bấm LÊN ở bước 3, vừa nhấc chân khỏi (2, 0) thì đỉnh thang (2, 2) sẽ tắt khiến bạn rơi ngược về (2, 0)! Nhưng lệnh LÊN đã được lưu lại: hãy chạy sang (5, 0) rồi quay ngược 3 bước về đạp (2, 0) đúng bước 9 để nâng Bóng lên tầng 2!",
            shadowMaxSteps = 6,
            start = GridCoord(0, 0),
            goal = GridCoord(7, 0),
            roads = listOf(
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(7, 0),
                GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(2, 0), GridCoord(5, 2)),
            inactiveRoads = listOf(GridCoord(2, 2), GridCoord(6, 0))
        ),

        // LEVEL 12 (K = 6): Subterranean Intercept (3 Floors — Zero Slack)
        LevelData(
            id = 12,
            name = "Subterranean Intercept",
            subtitle = "Màn 12 (Đột Biến 6 - 3 Tầng): Chốt thang đẩy Bóng xuống hầm ngầm (K = 6)",
            tutorialHint = "Gợi ý: Hầm ngầm tầng đáy (2, 0) -> (4, 0) bị ngăn bởi vực (1, 0)! Ở bước 1 khi bạn bấm LÊN tại (0, 0), vì sàn giữa (0, 2) đang tắt nên bạn vọt thẳng lên mái (0, 4) rồi tụt thang X=2 xuống tầng giữa (2, 2). Ở bước 7, hãy đạp công tắc (5, 2) để bật sàn (0, 2) chặn Bóng ở tầng giữa — khi đó lệnh XUỐNG tại X=2 sẽ đẩy Bóng tụt xuống hầm ngầm (2, 0) -> (4, 0)!",
            shadowMaxSteps = 6,
            start = GridCoord(0, 0),
            goal = GridCoord(7, 2),
            roads = listOf(
                GridCoord(0, 4), GridCoord(1, 4), GridCoord(2, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(7, 2),
                GridCoord(0, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0)
            ),
            ladders = listOf(0, 2),
            pressurePlates = listOf(GridCoord(5, 2), GridCoord(4, 0)),
            inactiveRoads = listOf(GridCoord(0, 2), GridCoord(6, 2))
        ),

        // LEVEL 13 (K = 7): Chain-Reaction Paradox (2 Floors — Zero Slack)
        LevelData(
            id = 13,
            name = "Chain-Reaction Paradox",
            subtitle = "Màn 13 (2 Tầng): Phản ứng dây chuyền 2 công tắc (K = 7)",
            tutorialHint = "Gợi ý: Nếu đi sang phải ngay từ đầu, bạn sẽ bị kẹt chết trên đảo (5, 0)-(6, 0) giữa hai vực thẳm! Hãy bước sang TRÁI chạm công tắc (1, 0) ở bước 1 trước, rồi mới leo thang X=3 sang phải rơi xuống (5, 0) -> (6, 0). Ở bước 8, Bóng sẽ kích hoạt xung điện 1 lượt giúp bạn vượt cầu (7, 0) sang công tắc (8, 0) để bắc cầu trên không (5, 2) cho Bóng ở bước 13!",
            shadowMaxSteps = 7,
            start = GridCoord(2, 0),
            goal = GridCoord(11, 0),
            roads = listOf(
                GridCoord(3, 2), GridCoord(4, 2), GridCoord(6, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0),
                GridCoord(5, 0), GridCoord(6, 0),
                GridCoord(8, 0), GridCoord(9, 0), GridCoord(11, 0)
            ),
            ladders = listOf(3),
            pressurePlates = listOf(GridCoord(1, 0), GridCoord(8, 0), GridCoord(6, 2)),
            inactiveRoads = listOf(GridCoord(5, 2), GridCoord(7, 0), GridCoord(10, 0))
        ),

        // LEVEL 14 (K = 7): Overhang Tunnel Drop (3 Floors — Zero Slack)
        LevelData(
            id = 14,
            name = "Overhang Tunnel Drop",
            subtitle = "Màn 14 (3 Tầng): Cửa sổ trời & Hầm mái vòm (K = 7)",
            tutorialHint = "Gợi ý: Công tắc (6, 2) nằm sâu dưới mái vòm đặc (6, 4) nên không thể rơi thẳng từ trên xuống, còn đường tầng giữa lại đứt gãy ở (3, 2)-(4, 2)! Hãy giữ công tắc (7, 0) ở bước 8 và bước 12 để Bóng vượt qua cầu mái (4, 4), sau đó NHẢ công tắc ở bước 13 để Bóng lọt qua cửa sổ trời (5, 4) xuống (5, 2) rồi tự bước vào hầm (6, 2) ở bước 14!",
            shadowMaxSteps = 7,
            start = GridCoord(0, 2),
            goal = GridCoord(9, 0),
            roads = listOf(
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(6, 4),
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(5, 2), GridCoord(6, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(9, 0)
            ),
            ladders = listOf(2),
            pressurePlates = listOf(GridCoord(7, 0), GridCoord(6, 2)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(4, 4), GridCoord(5, 4), GridCoord(8, 0))
        ),

        // LEVEL 15 (K = 8): The Grandmaster Paradox (3 Floors — Zero Slack)
        LevelData(
            id = 15,
            name = "The Grandmaster Paradox",
            subtitle = "Màn 15 (3 Tầng): Nghịch lý hồi quy 8 bước (K = 8)",
            tutorialHint = "Gợi ý: Xuất phát ở (2, 2), hãy đi sang TRÁI 2 bước (rơi xuống (1, 0) -> (0, 0)), leo thang X=0 lên (0, 2) rồi bước sang phải để rơi ngược lại (1, 0) và chạy tới (5, 0). Khi Bóng xuất hiện, hãy đạp công tắc (6, 0) ở các bước lẻ (9, 13, 15) để đưa Bóng lên mái nhà vượt qua (2, 4) và (4, 4), rồi bước sang (7, 0) ở bước 16 để thả Bóng rơi qua (5, 4) vào lồng công tắc (5, 2)!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 2),
            goal = GridCoord(9, 0),
            roads = listOf(
                GridCoord(0, 4), GridCoord(1, 4), GridCoord(3, 4),
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(5, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(9, 0)
            ),
            ladders = listOf(0),
            pressurePlates = listOf(GridCoord(6, 0), GridCoord(5, 2)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(2, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(8, 0))
        ),

        // LEVEL 16 (K = 7, 4 FLOORS Y = 0, 2, 4, 6): Four-Story Escalator (Zero Slack: 5 RIGHT + 2 UP = 7)
        // Player falls at (1,2) to Floor 1 (1,0), climbs Ladder X=2 to Floor 2 (2,2), walks to (4,2), climbs Ladder X=4 to Floor 3 (4,4), and walks to (5,4).
        // On Step 8 and Step 10, Player holds Floor-3 Switch (6,4) so Shadow stays on Floor 2 at (1,2), climbs X=2 to Floor 3 (2,4), walks to (4,4), and climbs X=4 to Floor 4 Penthouse (4,6) -> (5,6)!
        LevelData(
            id = 16,
            name = "Four-Story Escalator",
            subtitle = "Màn 16 (4 Tầng): Thang cuốn liên hoàn lên tầng thượng (K = 7)",
            tutorialHint = "Gợi ý: Toà tháp 4 tầng (Y = 0, 2, 4, 6)! Bạn bị rơi ở (1, 2) xuống tầng đáy nên sau 2 lần leo thang (X=2 và X=4) bạn chỉ lên tới tầng 3 (5, 4). Hãy đạp công tắc phụ (6, 4) ở bước 8 và bước 10 để giữ Bóng cao hơn bạn 1 tầng suốt hành trình — giúp Bóng vọt lên tận tầng 4 (5, 6) ở bước 14!",
            shadowMaxSteps = 7,
            start = GridCoord(0, 2),
            goal = GridCoord(8, 4),
            roads = listOf(
                GridCoord(4, 6), GridCoord(5, 6),
                GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(8, 4),
                GridCoord(0, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2),
                GridCoord(1, 0), GridCoord(2, 0)
            ),
            ladders = listOf(2, 4),
            pressurePlates = listOf(GridCoord(6, 4), GridCoord(5, 6)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(2, 4), GridCoord(7, 4))
        ),

        // LEVEL 17 (K = 7, 4 FLOORS Y = 0, 2, 4, 6): Skyscraper Cascade (Zero Slack: 5 RIGHT + 1 DOWN + 1 UP = 7)
        // Start on 4th-Floor Left Penthouse (0,6). Penthouse is split by gap (3,6), connected only by Floor-3 Skybridge (2,4)-(3,4)-(4,4)!
        // During Recording, Player steps onto (1,6) (OFF) and plunges 2 stories past empty (1,4) to Floor 2 (1,2), walks to (2,2), climbs DOWN X=2 to Floor 1 (2,0), walks to (4,0), climbs UP X=4 to Floor 2 (4,2) -> (5,2).
        // During Playback, Player holds (6,2) on Step 8 so Shadow crosses (1,6) on Floor 4, climbs DOWN X=2 to Floor-3 Skybridge (2,4)->(4,4), and climbs UP X=4 to Right Penthouse (4,6)->(5,6)!
        LevelData(
            id = 17,
            name = "Skyscraper Cascade",
            subtitle = "Màn 17 (4 Tầng): Nhảy vực 2 tầng & Cầu nối tầng không (K = 7)",
            tutorialHint = "Gợi ý: Xuất phát trên đỉnh tầng 4 (0, 6)! Ở bước 1 bạn rơi xuyên 2 tầng từ (1, 6) xuống tầng 2 (1, 2), tụt thang X=2 xuống tầng 1 (2, 0), chạy sang thang X=4 rồi leo lại lên tầng 2 (5, 2). Ở bước 8, hãy đạp công tắc (6, 2) để giữ Bóng trên tầng 4: khi đó cùng chuỗi lệnh (→ → ↓ → → ↑ →) sẽ dẫn Bóng tụt xuống cầu nối tầng 3 (2, 4)->(4, 4) rồi leo lên đỉnh tháp phải (5, 6)!",
            shadowMaxSteps = 7,
            start = GridCoord(0, 6),
            goal = GridCoord(8, 2),
            roads = listOf(
                GridCoord(0, 6), GridCoord(2, 6), GridCoord(4, 6), GridCoord(5, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(8, 2),
                GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0)
            ),
            ladders = listOf(2, 4),
            pressurePlates = listOf(GridCoord(6, 2), GridCoord(5, 6)),
            inactiveRoads = listOf(GridCoord(1, 6), GridCoord(7, 2))
        ),

        // LEVEL 18 (K = 8, 4 FLOORS Y = 0, 2, 4, 6): Quad-Floor Inverted Relay (Zero Slack: 2 LEFT + 2 UP + 4 RIGHT = 8)
        // Start in middle of Floor 2 at (2,2). Must go LEFT, LEFT, UP, UP (at X=0), RIGHT, RIGHT, RIGHT, RIGHT:
        // Player falls at (1,2) to (1,0)->(0,0), climbs X=0 twice to Floor 3 (0,4), steps RIGHT at (1,4) (empty!) and plunges 2 stories back to (1,0), then runs to (4,0)!
        // During Playback, Player holds (5,0) on odd steps (9, 13, 15) so Shadow stays on Floor 2 at (1,2), climbs X=0 twice to Floor 4 Penthouse (0,6), crosses Penthouse bridges (1,6) & (3,6),
        // and on Step 16 Player steps RIGHT to (6,0) so Shadow drops through Penthouse Trapdoor (4,6) into the isolated 3rd-Floor Vault (4,4)!
        LevelData(
            id = 18,
            name = "Quad-Floor Inverted Relay",
            subtitle = "Màn 18 (4 Tầng): Tháp ngược 4 tầng & Hầm kín tầng 3 (K = 8)",
            tutorialHint = "Gợi ý: Xuất phát ở (2, 2), hãy sang TRÁI 2 bước rơi xuống (0, 0), leo 2 nấc thang X=0 lên tầng 3 (0, 4) rồi bước sang phải để rơi tự do 2 tầng ngược về (1, 0) và chạy tới (4, 0)! Khi Bóng xuất hiện, hãy giữ công tắc (5, 0) ở các bước lẻ (9, 13, 15) để đưa Bóng lên tầng thượng Y=6 vượt qua (1, 6) và (3, 6), rồi bước sang (6, 0) ở bước 16 để thả Bóng rơi qua (4, 6) vào lồng kín tầng 3 (4, 4)!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 2),
            goal = GridCoord(8, 0),
            roads = listOf(
                GridCoord(0, 6), GridCoord(2, 6),
                GridCoord(0, 4), GridCoord(4, 4),
                GridCoord(0, 2), GridCoord(2, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(8, 0)
            ),
            ladders = listOf(0),
            pressurePlates = listOf(GridCoord(5, 0), GridCoord(4, 4)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(1, 6), GridCoord(3, 6), GridCoord(4, 6), GridCoord(7, 0))
        ),

        // LEVEL 19 (K = 8, 5 FLOORS Y = 0, 2, 4, 6, 8): Five-Story Babel (Zero Slack: 5 RIGHT + 2 UP + 1 DOWN = 8)
        // 5-Floor Skyscraper! At Ladder X=1, Floor 1 (1,0), Floor 3 (1,4), and Floor 5 (1,8) are permanent, while Floor 4 (1,6) is an InactiveRoad!
        // During Recording (RIGHT, UP, UP, RIGHT, RIGHT, RIGHT, DOWN, RIGHT):
        // Player climbs X=1 from (1,0) -> (1,4) -> skips OFF (1,6) straight to 5th-Floor Summit (1,8)! Walks across Floor 5 (1,8)->(3,8) (over Floor-4 gap (3,6)!), drops at (4,8) onto Floor 4 (4,6), climbs DOWN X=4 to Floor 3 (4,4)->(5,4).
        // During Playback: On Step 11, Player holds Switch (6,4) to materialize Floor 4 (1,6), intercepting Shadow on Floor 4! Shadow walks (1,6)->(2,6), falls through Floor-4 gap (3,6) onto Floor 3 (3,4)->(4,4), and climbs DOWN X=4 into the isolated Floor-2 Tunnel (4,2)->(5,2)!
        LevelData(
            id = 19,
            name = "Five-Story Babel",
            subtitle = "Màn 19 (5 Tầng): Tháp Babel 5 tầng & Chốt chặn thang siêu tốc (K = 8)",
            tutorialHint = "Gợi ý: Đại tháp 5 tầng (Y = 0, 2, 4, 6, 8)! Ở cột thang X=1, vì sàn tầng 4 (1, 6) đang tắt nên 2 lệnh LÊN đưa bạn vọt từ tầng 1 qua tầng 3 lên thẳng đỉnh tầng 5 (1, 8), vượt qua hố tầng 4 (3, 6) rồi hạ xuống tầng 3 (5, 4). Ở bước 11, hãy đạp công tắc (6, 4) để hiện sàn (1, 6) chặn Bóng ở tầng 4 — khiến Bóng rơi qua hố (3, 6) xuống tầng 3 rồi tụt thang X=4 vào hầm công tắc tầng 2 (5, 2)!",
            shadowMaxSteps = 8,
            start = GridCoord(0, 0),
            goal = GridCoord(8, 4),
            roads = listOf(
                GridCoord(1, 8), GridCoord(2, 8), GridCoord(3, 8),
                GridCoord(2, 6), GridCoord(4, 6),
                GridCoord(1, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(8, 4),
                GridCoord(4, 2), GridCoord(5, 2),
                GridCoord(0, 0), GridCoord(1, 0)
            ),
            ladders = listOf(1, 4),
            pressurePlates = listOf(GridCoord(6, 4), GridCoord(5, 2)),
            inactiveRoads = listOf(GridCoord(1, 6), GridCoord(7, 4))
        ),

        // LEVEL 20 (K = 8, 5 FLOORS Y = 0, 2, 4, 6, 8): Apex of Eternity (Zero Slack: 2 LEFT + 2 UP + 4 RIGHT = 8)
        // Ultimate 5-Floor Grandmaster Finale!
        // Start in center of Floor 3 at (2,4). Must go LEFT, LEFT, UP, UP (at X=0), RIGHT, RIGHT, RIGHT, RIGHT:
        // During Recording: Step 1 (LEFT) plunges 2 stories through (1,4) to Floor 1 (1,0), Step 2 (LEFT) to (0,0), Steps 3-4 (UP, UP) climb X=0 to Floor 2 (0,2) -> Floor 3 (0,4),
        // Step 5 (RIGHT) steps onto (1,4) (OFF!) and plunges 2 stories AGAIN back to Floor 1 (1,0), then Steps 6-8 walk to (4,0)!
        // During Playback: Player holds (5,0) on odd steps (9, 13, 15) so Shadow crosses (1,4) on Floor 3, climbs X=0 twice from Floor 3 (0,4) -> Floor 4 (0,6) -> Floor 5 Summit (0,8),
        // crosses 5th-Floor Skybridges (1,8) & (3,8), and on Step 16 Player steps RIGHT to (6,0) to drop Shadow through 5th-Floor Skylight (4,8) into the isolated 4th-Floor Sky Vault (4,6)!
        LevelData(
            id = 20,
            name = "Apex of Eternity",
            subtitle = "Màn 20 (5 Tầng - Finale): Đỉnh Vĩnh Hằng 5 tầng (K = 8)",
            tutorialHint = "Gợi ý: Xuất phát ở giữa tầng 3 (2, 4)! Trong 8 bước đầu (← ← ↑ ↑ → → → →), bạn rơi 2 tầng qua (1, 4) xuống đáy (1, 0) -> (0, 0), leo 2 tầng thang X=0 lên lại (0, 4), rồi bước sang phải để rơi 2 tầng lần nữa xuống (1, 0) và chạy tới (4, 0)! Khi Bóng xuất hiện, hãy giữ công tắc (5, 0) ở bước 9, 13, 15 để nâng Bóng đi từ tầng 3 leo vọt lên ĐỈNH TẦNG 5 (0, 8), vượt qua 2 cầu mây (1, 8) & (3, 8), rồi bước sang (6, 0) ở bước 16 để thả Bóng rơi qua (4, 8) vào lồng kín tầng 4 (4, 6)!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 4),
            goal = GridCoord(8, 0),
            roads = listOf(
                GridCoord(0, 8), GridCoord(2, 8),
                GridCoord(0, 6), GridCoord(4, 6),
                GridCoord(0, 4), GridCoord(2, 4),
                GridCoord(0, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(8, 0)
            ),
            ladders = listOf(0),
            pressurePlates = listOf(GridCoord(5, 0), GridCoord(4, 6)),
            inactiveRoads = listOf(GridCoord(1, 4), GridCoord(1, 8), GridCoord(3, 8), GridCoord(4, 8), GridCoord(7, 0))
        )
    )

    val defaultLevels: List<LevelData> = world1Levels + World2Levels.levels

    fun levelsForWorld(worldId: Int): List<LevelData> = defaultLevels.filter { it.worldId == worldId }
}
