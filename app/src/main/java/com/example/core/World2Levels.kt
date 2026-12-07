package com.example.core

/**
 * WORLD 2: DỊCH CHUYỂN (QUANTUM PORTALS — 20 Levels, IDs 21..40, across 3 to 6 Floors!).
 *
 * Signature Mechanics:
 * 1. Bidirectional Quantum Teleport Portals (`TeleportPair(id, portalA, portalB)`):
 *    - Stepping or falling onto `portalA` instantly teleports the entity to `portalB` on the same turn (and vice versa).
 *    - Supports multiple color-coded portal pairs (`#1` Violet, `#2` Teal, `#3` Gold) and Phantom Portals (portals located on inactive bridges that only materialize when a switch is held/flashed!).
 * 2. Multi-Way Crossroads Start (`Ngã Ba Đa Hướng`):
 *    - Every level starts at a central junction where at least 3–4 directions (`LEFT`, `RIGHT`, `UP`/`DOWN`) are immediately valid on Step 1, surrounded by multiple portal pairs and decoy branches.
 *    - Zero `oneWayTiles` anywhere in World 2 — no directional arrows give away the intended route!
 * 3. Levels 31..40 (W2-11 to W2-20):
 *    - Combine Multi-Pair Teleport Portals with Segmented Ladders (`LadderSegment`) and Dual-Channel 1-Tick Fly-By Bridges (Orange + Magenta) where the Shadow never parks on a switch.
 */
object World2Levels {

    val levels: List<LevelData> = listOf(
        // ==================== TIER 1: QUANTUM PORTAL MUTATIONS (W2-1 to W2-10, IDs 21..30) ====================

        // WORLD 2-1 (ID 21, K = 5, 3 Floors Y = 0, 2, 4): Quantum Crossroads
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (UP, LEFT, RIGHT, UP, RIGHT):
        // Step 1 (UP): (2,2)->(2,4). Step 2 (LEFT): steps onto inactive (1,4)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (3,0)[Portal 1B]!
        // Step 3 (RIGHT): (3,0)->(4,0). Step 4 (UP at X=4): (4,0)->(4,2). Step 5 (RIGHT): (4,2)->(5,2).
        // Playback: On Step 7, Player presses (7,2)[O] so (1,4)[Phantom Portal 2A] materializes! Shadow lands on (1,4) -> warps to (3,2)[Portal 2B],
        // walks (3,2)->(4,2), climbs X=4 to Roof (4,4), and steps onto Roof Switch (5,4)[O]!
        LevelData(
            id = 21,
            worldId = 2,
            name = "Quantum Crossroads",
            subtitle = "W2-1 (3 Tầng): Ngã tư lượng tử & Cổng dịch chuyển ẩn (K = 5)",
            tutorialHint = "Gợi ý: Xuất phát ở ngã tư (2, 2), hãy leo LÊN (2, 4) rồi bước sang TRÁI: vì (1, 4) đang tắt nên bạn rơi xuống Cổng #1 (1, 2) ➔ dịch chuyển tới (3, 0), đi sang (4, 0) rồi leo thang X=4 lên (5, 2). Ở bước 7, hãy đạp công tắc (7, 2) để bật Cổng Ẩn #2 tại (1, 4) giúp Bóng dịch chuyển sang (3, 2) rồi leo lên tầng mái (5, 4)!",
            shadowMaxSteps = 5,
            start = GridCoord(2, 2),
            goal = GridCoord(9, 2),
            roads = listOf(
                GridCoord(2, 4), GridCoord(4, 4), GridCoord(5, 4),
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(9, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 4),
                LadderSegment(4, 0, 4),
                LadderSegment(6, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(3, 0)),
                TeleportPair(2, GridCoord(1, 4), GridCoord(3, 2))
            ),
            pressurePlates = listOf(GridCoord(7, 2), GridCoord(5, 4)),
            inactiveRoads = listOf(GridCoord(1, 4), GridCoord(8, 2))
        ),

        // WORLD 2-2 (ID 22, K = 5, 3 Floors Y = 0, 2, 4): Twin-Portal Inversion
        // Crossroads Start at (3, 2) with 3 open moves (LEFT, RIGHT, DOWN).
        // Recording (DOWN, LEFT, LEFT, RIGHT, RIGHT):
        // Step 1 (DOWN at X=3): (3,2)->(3,0). Step 2 (LEFT): (3,0)->(2,0). Step 3 (LEFT): (2,0)->(1,0)[Portal 1A] -> warps to (2,4)[Portal 1B]!
        // Step 4 (RIGHT): steps onto inactive (3,4)[O] -> falls to (3,2). Step 5 (RIGHT): (3,2)->(4,2).
        // Playback: On Step 9, Player holds (6,2)[O] so Shadow walks across (3,4) on Step 9 and enters (4,4)[Portal 2A] on Step 10 -> warps to isolated Sky Vault (0,4)[Portal 2B + Orange Plate]!
        LevelData(
            id = 22,
            worldId = 2,
            name = "Twin-Portal Inversion",
            subtitle = "W2-2 (3 Tầng): Đảo chiều hai cặp cổng dịch chuyển (K = 5)",
            tutorialHint = "Gợi ý: Từ ngã ba (3, 2), hãy tụt XUỐNG (3, 0) rồi đi sang TRÁI 2 bước vào Cổng #1 (1, 0) ➔ xuất hiện trên tầng 3 (2, 4), sau đó bước sang phải rơi qua cầu ẩn (3, 4) về lại tầng 2 (4, 2). Ở bước 9, hãy đạp công tắc (6, 2) để giữ Bóng đi trên tầng 3 bước thẳng vào Cổng #2 (4, 4) ➔ dịch chuyển vào buồng công tắc biệt lập (0, 4)!",
            shadowMaxSteps = 5,
            start = GridCoord(3, 2),
            goal = GridCoord(8, 2),
            roads = listOf(
                GridCoord(0, 4), GridCoord(2, 4), GridCoord(4, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(8, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 2, 4),
                LadderSegment(3, 0, 2),
                LadderSegment(4, 0, 2),
                LadderSegment(6, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(2, 4)),
                TeleportPair(2, GridCoord(4, 4), GridCoord(0, 4))
            ),
            pressurePlates = listOf(GridCoord(6, 2), GridCoord(0, 4)),
            inactiveRoads = listOf(GridCoord(3, 4), GridCoord(7, 2))
        ),

        // WORLD 2-3 (ID 23, K = 6, 3 Floors Y = 0, 2, 4): Portal Elevator Intercept
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (LEFT, UP, RIGHT, RIGHT, DOWN, RIGHT):
        // Step 1 (LEFT): (2,2)->(1,2)[Portal 1A] -> warps to (0,0)[Portal 1B].
        // Step 2 (UP at X=0): skips inactive (0,2)[O + Phantom Portal 2A] and climbs to (0,4).
        // Steps 3-4 (RIGHT, RIGHT): (0,4)->(1,4)->(2,4). Step 5 (DOWN at X=2): (2,4)->(2,2). Step 6 (RIGHT): (2,2)->(3,2).
        // Playback: Step 7 (DOWN at X=3) to (3,0), Step 8 (RIGHT) to (4,0)[O] materializes (0,2)[Phantom Portal 2A] as Shadow climbs X=0, warping Shadow to (4,4)[Portal 2B]!
        LevelData(
            id = 23,
            worldId = 2,
            name = "Portal Elevator Intercept",
            subtitle = "W2-3 (3 Tầng): Chốt chặn cổng dịch chuyển giữa trục thang (K = 6)",
            tutorialHint = "Gợi ý: Bước sang TRÁI vào Cổng #1 (1, 2) ➔ (0, 0) rồi leo thang X=0 vọt lên đỉnh (0, 4) (vì (0, 2) đang tắt), đi sang (2, 4), tụt xuống (2, 2) rồi sang (3, 2). Ở bước 7 hãy tụt thang X=3 xuống (3, 0) và bước sang công tắc (4, 0) ở bước 8 để bật Cổng Ẩn #2 ngay giữa trục thang (0, 2), phóng Bóng sang nhánh mái phải (4, 4)!",
            shadowMaxSteps = 6,
            start = GridCoord(2, 2),
            goal = GridCoord(6, 0),
            roads = listOf(
                GridCoord(0, 4), GridCoord(1, 4), GridCoord(2, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(6, 2), GridCoord(7, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(6, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(0, 0, 4),
                LadderSegment(1, 0, 2),
                LadderSegment(2, 0, 4),
                LadderSegment(3, 0, 2),
                LadderSegment(6, 2, 4)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(0, 0)),
                TeleportPair(2, GridCoord(0, 2), GridCoord(4, 4))
            ),
            pressurePlates = listOf(GridCoord(4, 0), GridCoord(7, 2)),
            inactiveRoads = listOf(GridCoord(0, 2), GridCoord(5, 0))
        ),

        // WORLD 2-4 (ID 24, K = 5, 3 Floors Y = 0, 2, 4): Trapdoor Into Portal
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (DOWN, LEFT, RIGHT, RIGHT, RIGHT):
        // Step 1 (DOWN at X=2): (2,2)->(2,0). Step 2 (LEFT): (2,0)->(1,0)[Portal 1A] -> warps to (1,4)[Portal 1B].
        // Steps 3-4 (RIGHT, RIGHT): (1,4)->(2,4)->(3,4).
        // Step 5 (RIGHT): steps onto inactive (4,4)[O] -> falls onto (4,2)[Portal 2A] -> warps to (6,4)[Portal 2B]!
        // Playback: Step 6 (RIGHT) drops from (6,4) to (7,0)[O]. Hold (7,0)[O] on Step 10 so Shadow stops on active bridge (4,4).
        // On Step 11, step OFF (7,0) to (8,0) so (4,4) vanishes under stationary Shadow, dropping Shadow into (4,2)[Portal 2A] -> warping Shadow onto (6,4)[Portal 2B + Plate]!
        LevelData(
            id = 24,
            worldId = 2,
            name = "Trapdoor Into Portal",
            subtitle = "W2-4 (3 Tầng): Rút cầu thả Bóng rơi thẳng vào cổng dịch chuyển (K = 5)",
            tutorialHint = "Gợi ý: Tụt xuống (2, 0) rồi sang trái vào Cổng #1 (1, 0) ➔ (1, 4), đi sang phải 3 bước để rơi qua (4, 4) trúng Cổng #2 (4, 2) ➔ bay lên (6, 4), rồi bước tiếp sang phải rơi xuống công tắc (7, 0). Khi Bóng kết thúc bước 10 trên cầu (4, 4), hãy bước RA KHỎI (7, 0) ở bước 11 để thả Bóng rơi thẳng xuống Cổng #2 (4, 2) ➔ dịch chuyển vào giữ công tắc (6, 4)!",
            shadowMaxSteps = 5,
            start = GridCoord(2, 2),
            goal = GridCoord(10, 0),
            roads = listOf(
                GridCoord(1, 4), GridCoord(2, 4), GridCoord(3, 4), GridCoord(6, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(10, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 4),
                LadderSegment(4, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(1, 4)),
                TeleportPair(2, GridCoord(4, 2), GridCoord(6, 4))
            ),
            pressurePlates = listOf(GridCoord(7, 0), GridCoord(6, 4)),
            inactiveRoads = listOf(GridCoord(4, 4), GridCoord(9, 0))
        ),

        // WORLD 2-5 (ID 25, K = 6, 3 Floors Y = 0, 2, 4): Cross-Dimensional Weave
        // Crossroads Start at (3, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (UP, LEFT, RIGHT, RIGHT, DOWN, RIGHT):
        // Step 1 (UP at X=3): (3,2)->(3,4). Step 2 (LEFT): steps onto inactive (2,4)[O + Phantom Portal 2A] -> falls to (2,2)[Portal 1A] -> warps to (4,2)[Portal 1B].
        // Steps 3-4 (RIGHT, RIGHT): (4,2)->(5,2)->(6,2). Step 5 (DOWN at X=6): (6,2)->(6,0). Step 6 (RIGHT): (6,0)->(7,0).
        // Playback: On Step 8, Player stands on (7,0)[O] so Shadow lands on active (2,4)[Phantom Portal 2A] -> warps to (5,4)[Portal 2B],
        // walks (5,4)->(6,4)->(7,4), climbs DOWN X=7 to (7,2), and steps onto (8,2)[O]!
        LevelData(
            id = 25,
            worldId = 2,
            name = "Cross-Dimensional Weave",
            subtitle = "W2-5 (3 Tầng): Đan chéo hai luồng thang và cổng không gian (K = 6)",
            tutorialHint = "Gợi ý: Từ ngã tư (3, 2), hãy leo LÊN (3, 4) rồi bước sang TRÁI để rơi qua (2, 4) xuống Cổng #1 (2, 2) ➔ (4, 2), chạy sang (6, 2), tụt thang X=6 xuống (6, 0) rồi sang (7, 0). Ở bước 8 hãy đứng lại trên công tắc (7, 0) để Bóng đáp vào Cổng Ẩn #2 (2, 4) ➔ bay sang (5, 4) rồi tụt thang X=7 xuống công tắc (8, 2)!",
            shadowMaxSteps = 6,
            start = GridCoord(3, 2),
            goal = GridCoord(10, 0),
            roads = listOf(
                GridCoord(3, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(7, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2),
                GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(10, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 2),
                LadderSegment(3, 0, 4),
                LadderSegment(4, 0, 2),
                LadderSegment(5, 2, 4),
                LadderSegment(6, 0, 2),
                LadderSegment(7, 2, 4)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(2, 2), GridCoord(4, 2)),
                TeleportPair(2, GridCoord(2, 4), GridCoord(5, 4))
            ),
            pressurePlates = listOf(GridCoord(7, 0), GridCoord(8, 2)),
            inactiveRoads = listOf(GridCoord(2, 4), GridCoord(9, 0))
        ),

        // WORLD 2-6 (ID 26, K = 6, 3 Floors Y = 0, 2, 4): Triple-Gate Paradox
        // Crossroads Start at (3, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN) and 3 Teleport Pairs!
        // Recording (DOWN, LEFT, UP, RIGHT, RIGHT, RIGHT):
        // Step 1 (DOWN at X=3): (3,2)->(3,0). Step 2 (LEFT): (3,0)->(2,0)[Portal 1A] -> warps to (1,2)[Portal 1B].
        // Step 3 (UP at X=1): (1,2)->(1,4). Step 4 (RIGHT): steps onto inactive (2,4)[O + Phantom Portal 2A] -> falls to (2,2).
        // Steps 5-6 (RIGHT, RIGHT): (2,2)->(3,2)->(4,2).
        // Playback: Hold (6,2)[O] on Step 10 so Shadow steps onto active (2,4)[Phantom Portal 2A] -> warps to (5,4)[Portal 2B] -> walks to (7,4)[O]!
        LevelData(
            id = 26,
            worldId = 2,
            name = "Triple-Gate Paradox",
            subtitle = "W2-6 (3 Tầng): Mê cung 3 cặp cổng dịch chuyển & Nhánh cổng bẫy (K = 6)",
            tutorialHint = "Gợi ý: Cổng #3 ở (4, 0) là nhánh bẫy! Từ (3, 2) hãy tụt XUỐNG (3, 0), sang TRÁI vào Cổng #1 (2, 0) ➔ (1, 2), leo thang X=1 lên (1, 4), rồi đi sang phải 3 bước rơi qua (2, 4) về (4, 2). Ở bước 10, hãy giữ công tắc (6, 2) để Bóng bước vào Cổng Ẩn #2 (2, 4) ➔ dịch chuyển sang (5, 4) tới công tắc mái (7, 4)!",
            shadowMaxSteps = 6,
            start = GridCoord(3, 2),
            goal = GridCoord(8, 2),
            roads = listOf(
                GridCoord(0, 4), GridCoord(1, 4), GridCoord(3, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(7, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(8, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 2, 4),
                LadderSegment(2, 0, 2),
                LadderSegment(3, 0, 4),
                LadderSegment(5, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(2, 0), GridCoord(1, 2)),
                TeleportPair(2, GridCoord(2, 4), GridCoord(5, 4)),
                TeleportPair(3, GridCoord(4, 0), GridCoord(0, 4))
            ),
            pressurePlates = listOf(GridCoord(6, 2), GridCoord(7, 4)),
            inactiveRoads = listOf(GridCoord(2, 4), GridCoord(7, 2))
        ),

        // WORLD 2-7 (ID 27, K = 6, 3 Floors Y = 0, 2, 4): Mid-Shaft Portal Catch
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (DOWN, LEFT, LEFT, DOWN, RIGHT, RIGHT):
        // Step 1 (DOWN at X=2): (2,2)->(2,0). Step 2 (LEFT): (2,0)->(1,0). Step 3 (LEFT): (1,0)->(0,0)[Portal 1A] -> warps to (1,4)[Portal 1B].
        // Step 4 (DOWN at X=1): skips inactive (1,2)[O + Phantom Portal 2A] and lands on (1,0)!
        // Steps 5-6 (RIGHT, RIGHT): (1,0)->(2,0)->(3,0).
        // Playback: On Step 10, Player holds (4,0)[O] so Shadow climbing DOWN X=1 lands on active (1,2)[Phantom Portal 2A] -> warps to (4,4)[Portal 2B] -> (6,4)[O]!
        LevelData(
            id = 27,
            worldId = 2,
            name = "Mid-Shaft Portal Catch",
            subtitle = "W2-7 (3 Tầng): Đón lõng Bóng bằng cổng ẩn lưng chừng thang (K = 6)",
            tutorialHint = "Gợi ý: Tụt thang X=2 xuống (2, 0), đi sang TRÁI 2 bước vào Cổng #1 (0, 0) ➔ bay lên đỉnh thang (1, 4), rồi bấm XUỐNG ở bước 4 để tụt thẳng về (1, 0) và đi sang (3, 0). Ở bước 10, hãy đứng trên công tắc (5, 0) để bật Cổng Ẩn #2 tại (1, 2) đón Bóng ngay lưng chừng thang X=1 ➔ phóng Bóng lên (4, 4) -> (6, 4)!",
            shadowMaxSteps = 6,
            start = GridCoord(2, 2),
            goal = GridCoord(7, 0),
            roads = listOf(
                GridCoord(1, 4), GridCoord(2, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(7, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 4),
                LadderSegment(2, 0, 4),
                LadderSegment(3, 0, 2),
                LadderSegment(4, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(0, 0), GridCoord(1, 4)),
                TeleportPair(2, GridCoord(1, 2), GridCoord(4, 4))
            ),
            pressurePlates = listOf(GridCoord(5, 0), GridCoord(6, 4)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(6, 0))
        ),

        // WORLD 2-8 (ID 28, K = 7, 4 Floors Y = 0, 2, 4, 6): Four-Floor Quantum Spire
        // Crossroads Start at (2, 4) on Floor 3 with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (LEFT, DOWN, RIGHT, RIGHT, UP, RIGHT, RIGHT):
        // Step 1 (LEFT): (2,4)->(1,4). Step 2 (DOWN at X=1): skips inactive (1,2)[O + Phantom Portal 2A] to (1,0).
        // Step 3 (RIGHT): (1,0)->(2,0)[Portal 1A] -> warps to (3,2)[Portal 1B] on Floor 2!
        // Step 4 (RIGHT): (3,2)->(4,2). Step 5 (UP at X=4): (4,2)->(4,4). Steps 6-7 (RIGHT, RIGHT): (4,4)->(5,4)->(6,4).
        // Playback: On Step 9, Player holds (8,4)[O] so Shadow climbing DOWN X=1 lands on (1,2)[Phantom Portal 2A] -> warps to (2,4)[Portal 2B] on Floor 3,
        // walks (2,4)->(3,4)->(4,4), climbs X=4 to Floor 4 Penthouse (4,6), and walks to (6,6)[O]!
        LevelData(
            id = 28,
            worldId = 2,
            name = "Four-Floor Quantum Spire",
            subtitle = "W2-8 (4 Tầng): Tháp lượng tử 4 tầng & Dịch chuyển lệch tầng (K = 7)",
            tutorialHint = "Gợi ý: Xuất phát ở (2, 4), hãy sang TRÁI tới (1, 4), tụt thang X=1 xuống đáy (1, 0), bước sang phải vào Cổng #1 (2, 0) ➔ (3, 2), đi tới (4, 2) rồi leo thang X=4 lên tầng 3 (6, 4). Ở bước 9, hãy đạp công tắc (8, 4) để đón Bóng tại Cổng Ẩn #2 (1, 2) ➔ đưa Bóng về (2, 4) để lệnh LÊN ở X=4 đẩy Bóng vọt lên tận đỉnh tầng 4 (6, 6)!",
            shadowMaxSteps = 7,
            start = GridCoord(2, 4),
            goal = GridCoord(10, 4),
            roads = listOf(
                GridCoord(2, 6), GridCoord(4, 6), GridCoord(5, 6), GridCoord(6, 6),
                GridCoord(1, 4), GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(7, 4), GridCoord(8, 4), GridCoord(10, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 4),
                LadderSegment(2, 2, 6),
                LadderSegment(3, 0, 2),
                LadderSegment(4, 2, 6),
                LadderSegment(6, 0, 4)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(2, 0), GridCoord(3, 2)),
                TeleportPair(2, GridCoord(1, 2), GridCoord(2, 4))
            ),
            pressurePlates = listOf(GridCoord(8, 4), GridCoord(6, 6)),
            inactiveRoads = listOf(GridCoord(1, 2), GridCoord(9, 4))
        ),

        // WORLD 2-9 (ID 29, K = 7, 4 Floors Y = 0, 2, 4, 6): Inverted Sky Drop
        // Crossroads Start on Floor 4 Penthouse (2, 6) with 3 open moves (LEFT, RIGHT, DOWN).
        // Recording (RIGHT, DOWN, LEFT, LEFT, DOWN, RIGHT, RIGHT):
        // Step 1 (RIGHT): (2,6)->(3,6). Step 2 (DOWN at X=3): (3,6)->(3,4). Step 3 (LEFT): (3,4)->(2,4).
        // Step 4 (LEFT): steps onto inactive (1,4)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (3,2)[Portal 1B]!
        // Step 5 (DOWN at X=3): (3,2)->(3,0). Steps 6-7 (RIGHT, RIGHT): (3,0)->(4,0)->(5,0).
        // Playback: On Step 11, Player stands on (7,0)[O] so Shadow lands on active (1,4)[Phantom Portal 2A] -> warps to (5,6)[Portal 2B],
        // climbs DOWN X=5 to (5,4), and walks to (7,4)[O]!
        LevelData(
            id = 29,
            worldId = 2,
            name = "Inverted Sky Drop",
            subtitle = "W2-9 (4 Tầng): Nhảy tầng từ đỉnh tháp & Cổng dịch chuyển trên không (K = 7)",
            tutorialHint = "Gợi ý: Từ đỉnh tầng 4 (2, 6), hãy sang PHẢI, tụt thang X=3 xuống (3, 4), rồi đi sang TRÁI 2 bước rơi qua (1, 4) xuống Cổng #1 (1, 2) ➔ (3, 2), tụt tiếp xuống (3, 0) và chạy sang (5, 0). Ở bước 11, hãy đạp công tắc (7, 0) để bật Cổng Ẩn #2 tại (1, 4) phóng Bóng lên đỉnh phải (5, 6) rồi tụt thang X=5 xuống công tắc (7, 4)!",
            shadowMaxSteps = 7,
            start = GridCoord(2, 6),
            goal = GridCoord(9, 0),
            roads = listOf(
                GridCoord(1, 6), GridCoord(2, 6), GridCoord(3, 6), GridCoord(5, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(7, 4),
                GridCoord(1, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(9, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 2),
                LadderSegment(2, 4, 6),
                LadderSegment(3, 4, 6),
                LadderSegment(3, 0, 2),
                LadderSegment(5, 0, 6)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(3, 2)),
                TeleportPair(2, GridCoord(1, 4), GridCoord(5, 6))
            ),
            pressurePlates = listOf(GridCoord(7, 0), GridCoord(7, 4)),
            inactiveRoads = listOf(GridCoord(1, 4), GridCoord(8, 0))
        ),

        // WORLD 2-10 (ID 30, K = 8, 5 Floors Y = 0, 2, 4, 6, 8): Five-Story Wormhole
        // Crossroads Start at (2, 4) on Floor 3 with 4 open moves (LEFT, RIGHT, UP, DOWN) and 3 Teleport Pairs!
        // Recording (UP, LEFT, RIGHT, UP, RIGHT, RIGHT, DOWN, RIGHT):
        // Step 1 (UP at X=2): (2,4)->(2,6). Step 2 (LEFT): steps onto inactive (1,6)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (2,0)[Portal 1B]!
        // Step 3 (RIGHT): (2,0)->(3,0). Step 4 (UP at X=3): (3,0)->(3,2). Steps 5-6 (RIGHT, RIGHT): (3,2)->(4,2)->(5,2).
        // Step 7 (DOWN at X=5): (5,2)->(5,0). Step 8 (RIGHT): (5,0)->(6,0).
        // Playback: On Step 10, Player stands on (8,0)[O] so Shadow lands on (1,6)[Phantom Portal 2A] -> warps to (3,6)[Portal 2B],
        // walks to (4,6), climbs X=4 to Floor 5 Summit (4,8)->(6,8), climbs DOWN X=6 to (6,6), and steps onto (7,6)[O]!
        LevelData(
            id = 30,
            worldId = 2,
            name = "Five-Story Wormhole",
            subtitle = "W2-10 (5 Tầng): Lỗ sâu vũ trụ 5 tầng & 3 cặp cổng lượng tử (K = 8)",
            tutorialHint = "Gợi ý: Từ tâm tầng 3 (2, 4), hãy leo LÊN (2, 6) rồi bước sang TRÁI rơi xuyên qua (1, 6) xuống Cổng #1 (1, 2) ➔ (2, 0), đi sang (3, 0), leo thang X=3 lên (3, 2), chạy sang (5, 2) rồi tụt thang X=5 xuống (6, 0). Ở bước 10, hãy đạp công tắc (8, 0) để mở Cổng Ẩn #2 (1, 6) ➔ đưa Bóng sang (3, 6) leo lên đỉnh tầng 5 (4, 8)->(6, 8) rồi tụt xuống công tắc (7, 6)!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 4),
            goal = GridCoord(10, 0),
            roads = listOf(
                GridCoord(0, 8), GridCoord(4, 8), GridCoord(5, 8), GridCoord(6, 8),
                GridCoord(2, 6), GridCoord(3, 6), GridCoord(4, 6), GridCoord(6, 6), GridCoord(7, 6),
                GridCoord(0, 4), GridCoord(2, 4), GridCoord(3, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(10, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(0, 4, 8),
                LadderSegment(1, 0, 2),
                LadderSegment(2, 2, 6),
                LadderSegment(3, 0, 6),
                LadderSegment(4, 6, 8),
                LadderSegment(5, 0, 2),
                LadderSegment(6, 6, 8)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(1, 6), GridCoord(3, 6)),
                TeleportPair(3, GridCoord(3, 4), GridCoord(0, 8))
            ),
            pressurePlates = listOf(GridCoord(8, 0), GridCoord(7, 6)),
            inactiveRoads = listOf(GridCoord(1, 6), GridCoord(9, 0))
        ),

        // ==================== TIER 2: DUAL-CHANNEL FLY-BY + MULTI-PORTAL RELAYS (W2-11 to W2-20, IDs 31..40) ====================

        // WORLD 2-11 (ID 31, K = 7, 3 Floors Y = 0, 2, 4): Quantum Fly-By Relay
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (LEFT, LEFT, RIGHT, UP, RIGHT, RIGHT, RIGHT):
        // Step 1 (LEFT): (2,2)->(1,2). Step 2 (LEFT): steps onto inactive (0,2)[O + Phantom Portal 2A] -> falls to (0,0).
        // Step 3 (RIGHT): (0,0)->(1,0)[Portal 1A] -> warps to (3,0)[Portal 1B]!
        // Step 4 (UP at X=3): (3,0)->(3,2). Steps 5-7 (RIGHT x3): (3,2)->(4,2)->(5,2)->(6,2).
        // Playback: Step 8 (RIGHT) to (7,2), Step 9 (RIGHT) to (8,2)[O] materializes (0,2)[Phantom Portal 2A] so Shadow warps to (2,2)[Portal 2B]!
        // Step 10 (LEFT) to (7,2), Step 11 (UP at X=7) to (7,4) while Shadow climbs X=3 from (3,2) to (3,4).
        // Steps 12-14: Shadow flies across (4,4)[M] -> (5,4)[O] -> (6,4) while Player crosses (8,4)[M] -> (9,4)[O] -> (10,4)[GOAL]!
        LevelData(
            id = 31,
            worldId = 2,
            name = "Quantum Fly-By Relay",
            subtitle = "W2-11 (3 Tầng): Cổng dịch chuyển & Lướt sóng công tắc 2 màu (K = 7)",
            tutorialHint = "Gợi ý: Từ ngã tư (2, 2), hãy đi sang TRÁI 2 bước rơi qua (0, 2) xuống (0, 0), bước sang phải vào Cổng #1 (1, 0) ➔ (3, 0), leo thang X=3 lên (3, 2) rồi chạy sang (6, 2). Ở bước 9, hãy chạm công tắc Cam (8, 2) để Bóng bước vào Cổng Ẩn #2 (0, 2) ➔ quay về (2, 2) rồi leo lên tầng 3 lướt qua 2 công tắc (4, 4)[Hồng] -> (5, 4)[Cam] mở cầu cho bạn ở tầng 3!",
            shadowMaxSteps = 7,
            start = GridCoord(2, 2),
            goal = GridCoord(10, 4),
            roads = listOf(
                GridCoord(1, 4), GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(7, 4), GridCoord(10, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 2, 4),
                LadderSegment(2, 0, 2),
                LadderSegment(2, 2, 4),
                LadderSegment(3, 0, 4),
                LadderSegment(6, 0, 2),
                LadderSegment(7, 2, 4),
                LadderSegment(8, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(3, 0)),
                TeleportPair(2, GridCoord(0, 2), GridCoord(2, 2)),
                TeleportPair(3, GridCoord(5, 0), GridCoord(1, 4))
            ),
            pressurePlates = listOf(GridCoord(8, 2), GridCoord(5, 4)),
            inactiveRoads = listOf(GridCoord(0, 2), GridCoord(9, 4)),
            secondaryPressurePlates = listOf(GridCoord(4, 4)),
            secondaryInactiveRoads = listOf(GridCoord(8, 4))
        ),

        // WORLD 2-12 (ID 32, K = 8, 3 Floors Y = 0, 2, 4): Ghost Overpass Portal
        // Crossroads Start at (3, 4) on Floor 3 with 3 open moves (LEFT, RIGHT, DOWN) and 3 Teleport Pairs!
        // Column X=3 only has LadderSegment(3, 0, 2) + decoy top LadderSegment(3, 2, 4)? Wait: to prevent climbing (3,0)->(3,2)->(3,4) in column X=3,
        // put the Floor 3->2 start ladder at X=3 (LadderSegment(3, 2, 4)) and the Floor 1->2 ladder at X=2 (LadderSegment(2, 0, 2))!
        // Wait: if LadderSegment(3, 0, 2) is at X=3, then at start=(3, 4) how can Player go DOWN at Step 1? By putting a decoy portal or putting start=(3, 4) with LadderSegment(3, 2, 4) and Floor 1->2 ladder at X=3? No! If X=3 had both (3,0,2) and (3,2,4), X=3 would connect 0->2->4!
        // So keep X=3 strictly LadderSegment(3, 0, 2), and give start=(3, 4) a ladder UP or DOWN at X=3? No, start at (2, 4) where LadderSegment(2, 2, 4) connects Floor 3 to Floor 2!
        // Wait: if start=(3, 4) and we want 3 valid moves from (3, 4) at Step 1 while X=3 has LadderSegment(3, 0, 2):
        // What if start=(2, 4) with LEFT->(1,4), RIGHT->(3,4), DOWN->(2,2) via LadderSegment(2, 2, 4)?
        // Let's trace start=(3, 4) vs start=(2, 4):
        // With start=(3, 4), if (4, 4) is to the right, (2, 4) is to the left, and what if X=3 has NO ladder at Y=4, then only LEFT and RIGHT are valid at (3, 4).
        // To have 3 valid moves at Step 1 AND keep X=3 strictly LadderSegment(3, 0, 2), put start=(2, 4) with LadderSegment(2, 2, 4), OR put start=(3, 2) with LadderSegment(3, 0, 2)!
        // Let's trace ID 32 with start=(3, 4) AND a 1-story roof balcony (3, 6) via LadderSegment(3, 4, 6) (disjoint from LadderSegment(3, 0, 2)!)!
        // BINGO! Column X=3 has TWO disjoint ladders: LadderSegment(3, 0, 2) (Floor 1-2) and LadderSegment(3, 4, 6) (Floor 3-4 decoy balcony), with NO ladder between Y=2 and Y=4!
        // That means from (3, 2) pressing UP is 100% BLOCKED (cannot shortcut from (3, 2) to (3, 4)!), while from start=(3, 4) you have 3 valid moves (LEFT to (2,4), RIGHT to (4,4), UP to decoy (3,6))!
        LevelData(
            id = 32,
            worldId = 2,
            name = "Ghost Overpass Portal",
            subtitle = "W2-12 (3 Tầng): Cầu vượt bóng ma & Thang đứt đoạn cột X=3 (K = 8)",
            tutorialHint = "Gợi ý: Cột X=3 bị ngắt thang giữa tầng 2 và tầng 3! Từ (3, 4) hãy đi sang TRÁI 2 bước rơi qua (1, 4) xuống Cổng #1 (1, 2) ➔ (2, 0), sang (3, 0), leo thang X=3 lên (3, 2), đi sang (5, 2) rồi tụt thang X=5 xuống (6, 0). Ở bước 10, hãy đạp công tắc Cam (8, 0) để Bóng bước vào Cổng Ẩn #2 (1, 4) ➔ dịch chuyển sang (3, 2), đi sang thang X=4 leo lên tầng 3 lướt qua (5, 4)[Hồng] -> (6, 4)[Cam]!",
            shadowMaxSteps = 8,
            start = GridCoord(3, 4),
            goal = GridCoord(11, 2),
            roads = listOf(
                GridCoord(2, 6), GridCoord(3, 6), GridCoord(4, 6),
                GridCoord(0, 4), GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(10, 2), GridCoord(11, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(10, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 2),
                LadderSegment(2, 4, 6),
                LadderSegment(3, 0, 2),
                LadderSegment(3, 4, 6),
                LadderSegment(4, 2, 4),
                LadderSegment(5, 0, 2),
                LadderSegment(6, 2, 4),
                LadderSegment(7, 0, 2),
                LadderSegment(10, 0, 2)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(1, 4), GridCoord(3, 2)),
                TeleportPair(3, GridCoord(0, 2), GridCoord(0, 4))
            ),
            pressurePlates = listOf(GridCoord(8, 0), GridCoord(6, 4)),
            inactiveRoads = listOf(GridCoord(1, 4), GridCoord(10, 0)),
            secondaryPressurePlates = listOf(GridCoord(5, 4)),
            secondaryInactiveRoads = listOf(GridCoord(9, 0))
        ),

        // WORLD 2-13 (ID 33, K = 8, 4 Floors Y = 0, 2, 4, 6): Phase-Shift Wormhole
        // Crossroads Start at (3, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN) and 3 Teleport Pairs!
        // Walking RIGHT, RIGHT from start hits Decoy Portal #3 (5, 2) -> (0, 6)!
        // Recording (UP, LEFT, LEFT, RIGHT, UP, RIGHT, DOWN, RIGHT):
        // Step 1 (UP at X=3): (3,2)->(3,4). Step 2 (LEFT): (3,4)->(2,4).
        // Step 3 (LEFT): steps onto inactive (1,4)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (2,0)[Portal 1B]!
        // Step 4 (RIGHT): (2,0)->(3,0). Step 5 (UP at X=3): (3,0)->(3,2). Step 6 (RIGHT): (3,2)->(4,2).
        // Step 7 (DOWN at X=4): (4,2)->(4,0). Step 8 (RIGHT): (4,0)->(5,0).
        // Playback: Step 11 Player presses (8,0)[O] so Shadow lands on (1,4)[Phantom Portal 2A] -> warps to (3,4)[Portal 2B],
        // walks to (4,4), climbs X=4 to Floor 4 (4,6), steps onto (5,6)[M] at Step 14, climbs DOWN X=5 to (5,4)[O] at Step 15, and exits to (6,4) at Step 16!
        LevelData(
            id = 33,
            worldId = 2,
            name = "Phase-Shift Wormhole",
            subtitle = "W2-13 (4 Tầng): Dịch pha lỗ sâu & Bẫy dịch chuyển tầng 2 (K = 8)",
            tutorialHint = "Gợi ý: Nếu đi sang phải tới (5, 2) bạn sẽ dính Cổng Bẫy #3 bay lên (0, 6)! Từ ngã tư (3, 2), hãy leo LÊN (3, 4), đi sang TRÁI 2 bước rơi qua (1, 4) xuống Cổng #1 (1, 2) ➔ (2, 0), sang (3, 0), leo lên (3, 2)->(4, 2) rồi tụt thang X=4 xuống (4, 0)->(5, 0). Ở bước 11 hãy đạp công tắc (8, 0) để Bóng vào Cổng Ẩn #2 (1, 4) ➔ (3, 4) rồi leo thang X=4 lên tầng 4 lướt qua (5, 6)[Hồng] -> tụt xuống (5, 4)[Cam]!",
            shadowMaxSteps = 8,
            start = GridCoord(3, 2),
            goal = GridCoord(11, 4),
            roads = listOf(
                GridCoord(0, 6), GridCoord(1, 6), GridCoord(2, 6), GridCoord(4, 6), GridCoord(5, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(8, 4), GridCoord(11, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 2),
                LadderSegment(2, 4, 6),
                LadderSegment(3, 0, 4),
                LadderSegment(4, 0, 2),
                LadderSegment(4, 4, 6),
                LadderSegment(5, 4, 6),
                LadderSegment(6, 0, 2),
                LadderSegment(8, 0, 4)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(1, 4), GridCoord(3, 4)),
                TeleportPair(3, GridCoord(5, 2), GridCoord(0, 6))
            ),
            pressurePlates = listOf(GridCoord(8, 0), GridCoord(5, 4)),
            inactiveRoads = listOf(GridCoord(1, 4), GridCoord(10, 4)),
            secondaryPressurePlates = listOf(GridCoord(5, 6)),
            secondaryInactiveRoads = listOf(GridCoord(9, 4))
        ),

        // WORLD 2-14 (ID 34, K = 8, 4 Floors Y = 0, 2, 4, 6): Ping-Pong Portal Relay
        // Crossroads Start at (2, 4) on Floor 3 with 4 open moves (LEFT, RIGHT, UP, DOWN) and 3 Teleport Pairs!
        // Shadow warps through TWO portals during Playback: Portal #2 (1,6)->(3,4) on Move 2, and Portal #3 (5,6)->(6,4) on Move 5!
        // Recording (UP, LEFT, RIGHT, UP, RIGHT, DOWN, RIGHT, RIGHT):
        // Step 1 (UP at X=2): (2,4)->(2,6). Step 2 (LEFT): steps onto inactive (1,6)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (2,0)[Portal 1B]!
        // Step 3 (RIGHT): (2,0)->(3,0). Step 4 (UP at X=3): (3,0)->(3,2). Step 5 (RIGHT): (3,2)->(4,2).
        // Step 6 (DOWN at X=4): (4,2)->(4,0). Steps 7-8 (RIGHT, RIGHT): (4,0)->(5,0)->(6,0).
        // Playback: Step 10 Player presses (8,0)[O] so Shadow warps (1,6)->(3,4)[Portal 2B], walks to (4,4), climbs X=4 to (4,6),
        // steps onto (5,6)[Portal 3A] -> warps to (6,4)[Portal 3B], climbs DOWN X=6 to (6,2)[M] at Step 14, steps onto (7,2)[O] at Step 15, and exits to (8,2) at Step 16!
        LevelData(
            id = 34,
            worldId = 2,
            name = "Ping-Pong Portal Relay",
            subtitle = "W2-14 (4 Tầng): Dịch chuyển liên hoàn 2 chặng qua 3 cặp cổng (K = 8)",
            tutorialHint = "Gợi ý: Từ (2, 4), hãy leo LÊN (2, 6), bước sang TRÁI rơi qua (1, 6) xuống Cổng #1 (1, 2) ➔ (2, 0), đi sang (3, 0), leo lên (3, 2)->(4, 2), tụt xuống (4, 0) rồi chạy sang (6, 0). Ở bước 10 hãy đạp công tắc (8, 0) để Bóng vào Cổng Ẩn #2 (1, 6) ➔ (3, 4), leo lên (4, 6) rồi bước tiếp vào Cổng #3 (5, 6) ➔ (6, 4) để tụt thang X=6 xuống quét qua (6, 2)[Hồng] -> (7, 2)[Cam]!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 4),
            goal = GridCoord(10, 4),
            roads = listOf(
                GridCoord(2, 6), GridCoord(4, 6), GridCoord(5, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(6, 4), GridCoord(7, 4), GridCoord(10, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(1, 0, 2),
                LadderSegment(2, 0, 6),
                LadderSegment(3, 0, 4),
                LadderSegment(4, 0, 2),
                LadderSegment(4, 4, 6),
                LadderSegment(6, 2, 4),
                LadderSegment(7, 0, 4)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(1, 6), GridCoord(3, 4)),
                TeleportPair(3, GridCoord(5, 6), GridCoord(6, 4))
            ),
            pressurePlates = listOf(GridCoord(8, 0), GridCoord(7, 2)),
            inactiveRoads = listOf(GridCoord(1, 6), GridCoord(9, 4)),
            secondaryPressurePlates = listOf(GridCoord(6, 2)),
            secondaryInactiveRoads = listOf(GridCoord(8, 4))
        ),

        // WORLD 2-15 (ID 35, K = 8, 4 Floors Y = 0, 2, 4, 6): Hold-And-Release Portal Drop
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Floor 4 has two consecutive Orange bridges (3,6)[O] and (4,6)[O]!
        // Recording (DOWN, LEFT, RIGHT, RIGHT, DOWN, RIGHT, UP, RIGHT):
        // Step 1 (DOWN at X=2): (2,2)->(2,0). Step 2 (LEFT): (2,0)->(1,0)[Portal 1A] -> warps to (2,6)[Portal 1B] on Floor 4!
        // Step 3 (RIGHT): steps onto inactive (3,6)[O] -> falls to (3,2). Step 4 (RIGHT): (3,2)->(4,2).
        // Step 5 (DOWN at X=4): (4,2)->(4,0). Step 6 (RIGHT): (4,0)->(5,0). Step 7 (UP at X=5): (5,0)->(5,2). Step 8 (RIGHT): (5,2)->(6,2).
        // Playback: On Step 11 Player steps ON (9,2)[O] so Shadow crosses (3,6)[O]. On Step 12 Player climbs OFF (9,2)[O] to (9,4) so Shadow drops through (4,6)[O]
        // onto Floor 3 (4,4)[Portal 2A] -> warps to (5,6)[Portal 2B], climbs DOWN X=5 to (5,4), steps onto (6,4)[M] at Step 14, climbs UP X=6 to (6,6)[O] at Step 15, and exits to (7,6)!
        LevelData(
            id = 35,
            worldId = 2,
            name = "Hold-And-Release Portal Drop",
            subtitle = "W2-15 (4 Tầng): Giữ rồi nhả cầu sập thả Bóng vào cổng tầng 3 (K = 8)",
            tutorialHint = "Gợi ý: Từ (2, 2), hãy tụt XUỐNG (2, 0), sang TRÁI vào Cổng #1 (1, 0) ➔ bay lên đỉnh (2, 6), đi sang phải rơi qua (3, 6) xuống (3, 2)->(4, 2), tụt xuống (4, 0)->(5, 0) rồi leo lên (5, 2)->(6, 2). Ở bước 11 hãy đạp công tắc (9, 2) cứu Bóng qua (3, 6), rồi leo LÊN (9, 4) ngay ở bước 12 để nhả cầu (4, 6) thả Bóng rơi trúng Cổng #2 (4, 4) ➔ (5, 6)!",
            shadowMaxSteps = 8,
            start = GridCoord(2, 2),
            goal = GridCoord(12, 6),
            roads = listOf(
                GridCoord(2, 6), GridCoord(5, 6), GridCoord(6, 6), GridCoord(7, 6), GridCoord(9, 6), GridCoord(12, 6),
                GridCoord(2, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(9, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2), GridCoord(9, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(9, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 4),
                LadderSegment(4, 0, 4),
                LadderSegment(5, 0, 2),
                LadderSegment(5, 4, 6),
                LadderSegment(6, 4, 6),
                LadderSegment(7, 0, 2),
                LadderSegment(9, 0, 6)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(2, 6)),
                TeleportPair(2, GridCoord(4, 4), GridCoord(5, 6)),
                TeleportPair(3, GridCoord(7, 6), GridCoord(1, 2))
            ),
            pressurePlates = listOf(GridCoord(9, 2), GridCoord(6, 6)),
            inactiveRoads = listOf(GridCoord(3, 6), GridCoord(4, 6), GridCoord(11, 6)),
            secondaryPressurePlates = listOf(GridCoord(6, 4)),
            secondaryInactiveRoads = listOf(GridCoord(10, 6))
        ),

        // WORLD 2-16 (ID 36, K = 9, 5 Floors Y = 0, 2, 4, 6, 8): Five-Floor Quantum Hub
        // Crossroads Start at (3, 4) on Floor 3 with 4 open moves (LEFT, RIGHT, UP, DOWN) and 3 Teleport Pairs!
        // Recording (UP, LEFT, LEFT, RIGHT, UP, RIGHT, DOWN, RIGHT, RIGHT):
        // Step 1 (UP at X=3): (3,4)->(3,6). Step 2 (LEFT): (3,6)->(2,6).
        // Step 3 (LEFT): steps onto inactive (1,6)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (2,0)[Portal 1B]!
        // Step 4 (RIGHT): (2,0)->(3,0). Step 5 (UP at X=3): (3,0)->(3,2). Step 6 (RIGHT): (3,2)->(4,2).
        // Step 7 (DOWN at X=4): (4,2)->(4,0). Steps 8-9 (RIGHT, RIGHT): (4,0)->(5,0)->(6,0).
        // Playback: Step 12 Player presses (9,0)[O] so Shadow lands on (1,6)[Phantom Portal 2A] -> warps to (3,6)[Portal 2B],
        // walks to (4,6), climbs X=4 to Floor 5 (4,8)->(5,8), climbs DOWN X=5 to (5,6)[M] at Step 16, walks to (6,6)[O] at Step 17, and exits to (7,6) at Step 18!
        LevelData(
            id = 36,
            worldId = 2,
            name = "Five-Floor Quantum Hub",
            subtitle = "W2-16 (5 Tầng): Trung tâm dịch chuyển 5 tầng & Bẫy cổng tầng 2 (K = 9)",
            tutorialHint = "Gợi ý: Đừng đi thẳng sang (5, 2) vì Cổng Bẫy #3 sẽ phóng bạn lên cô đảo (0, 8)! Từ tâm tầng 3 (3, 4), hãy leo LÊN (3, 6), đi sang TRÁI 2 bước rơi qua (1, 6) xuống Cổng #1 (1, 2) ➔ (2, 0), sang (3, 0), leo lên (3, 2)->(4, 2) rồi tụt thang X=4 xuống (4, 0)->(6, 0). Ở bước 12 hãy đạp công tắc (9, 0) để Bóng vào Cổng Ẩn #2 (1, 6) ➔ (3, 6) leo lên đỉnh tầng 5 (4, 8)->(5, 8) rồi tụt xuống quét (5, 6)[Hồng] -> (6, 6)[Cam]!",
            shadowMaxSteps = 9,
            start = GridCoord(3, 4),
            goal = GridCoord(12, 6),
            roads = listOf(
                GridCoord(0, 8), GridCoord(1, 8), GridCoord(2, 8), GridCoord(4, 8), GridCoord(5, 8),
                GridCoord(2, 6), GridCoord(3, 6), GridCoord(4, 6), GridCoord(5, 6), GridCoord(6, 6), GridCoord(7, 6),
                GridCoord(9, 6), GridCoord(12, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(9, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2), GridCoord(9, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(9, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 4),
                LadderSegment(2, 6, 8),
                LadderSegment(3, 0, 6),
                LadderSegment(4, 0, 4),
                LadderSegment(4, 6, 8),
                LadderSegment(5, 6, 8),
                LadderSegment(7, 0, 2),
                LadderSegment(9, 0, 6)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 2), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(1, 6), GridCoord(3, 6)),
                TeleportPair(3, GridCoord(5, 2), GridCoord(0, 8))
            ),
            pressurePlates = listOf(GridCoord(9, 0), GridCoord(6, 6)),
            inactiveRoads = listOf(GridCoord(1, 6), GridCoord(11, 6)),
            secondaryPressurePlates = listOf(GridCoord(5, 6)),
            secondaryInactiveRoads = listOf(GridCoord(10, 6))
        ),

        // WORLD 2-17 (ID 37, K = 9, 5 Floors Y = 0, 2, 4, 6, 8): Counter-Current Portals 5F
        // Opposite-Direction Crossing via Teleport! Start on Floor 5 (3, 8) with 3 open moves (LEFT, RIGHT, DOWN), Goal on LEFT of Floor 4 at (1, 6)!
        // Recording (LEFT, LEFT, RIGHT, DOWN, RIGHT, RIGHT, DOWN, RIGHT, RIGHT):
        // Step 1 (LEFT): (3,8)->(2,8). Step 2 (LEFT): steps onto inactive (1,8)[O + Phantom Portal 2A] -> falls to (1,2)[Portal 1A] -> warps to (2,4)[Portal 1B]!
        // Step 3 (RIGHT): (2,4)->(3,4). Step 4 (DOWN at X=3): (3,4)->(3,2). Steps 5-6 (RIGHT, RIGHT): (3,2)->(4,2)->(5,2).
        // Step 7 (DOWN at X=5): (5,2)->(5,0). Steps 8-9 (RIGHT, RIGHT): (5,0)->(6,0)->(7,0).
        // Playback: Step 10 (UP at X=7) to (7,2), Step 11 (RIGHT) to (8,2)[O] materializes (1,8)[Phantom Portal 2A] so Shadow warps to (7,8)[Portal 2B]!
        // Step 12 (RIGHT): Player enters (9,2)[Portal 3A] -> warps to (7,6)[Portal 3B] on Floor 4!
        // Steps 13..18 (LEFT x6): Player runs RIGHT-TO-LEFT (7,6)->(6,6)->(5,6)->(4,6)->(3,6)[M]->(2,6)[O]->(1,6)[GOAL] while Shadow runs LEFT-TO-RIGHT (8,8)->(8,6)->(10,6)->(10,4)[M]->(11,4)[O]->(12,4)!
        LevelData(
            id = 37,
            worldId = 2,
            name = "Counter-Current Portals 5F",
            subtitle = "W2-17 (5 Tầng): Dịch chuyển ngược dòng — Người chạy Trái, Bóng chạy Phải (K = 9)",
            tutorialHint = "Gợi ý: Cột Đích nằm ở BÊN TRÁI tầng 4 (1, 6)! Từ đỉnh (2, 8), hãy sang TRÁI 2 bước rơi qua (0, 8) xuống Cổng #1 (0, 2) ➔ (2, 4), sang (3, 4), tụt thang X=3 xuống (3, 2)->(5, 2) rồi tụt thang X=5 xuống (5, 0)->(7, 0). Ở bước 10 hãy leo thang X=7 lên (7, 2), đạp công tắc (8, 2) ở bước 11 để phóng Bóng qua Cổng Ẩn #2 (0, 8) ➔ (7, 8), rồi bước vào Cổng #3 (9, 2) ➔ bay lên (7, 6) và chạy NGƯỢC VỀ BÊN TRÁI tới Đích!",
            shadowMaxSteps = 9,
            start = GridCoord(2, 8),
            goal = GridCoord(1, 6),
            roads = listOf(
                GridCoord(1, 8), GridCoord(2, 8), GridCoord(3, 8), GridCoord(7, 8), GridCoord(8, 8),
                GridCoord(1, 6), GridCoord(4, 6), GridCoord(5, 6), GridCoord(6, 6), GridCoord(7, 6), GridCoord(8, 6), GridCoord(9, 6), GridCoord(10, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(10, 4), GridCoord(11, 4), GridCoord(12, 4),
                GridCoord(0, 2), GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(7, 2), GridCoord(8, 2), GridCoord(9, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0), GridCoord(9, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(0, 0, 2),
                LadderSegment(2, 4, 8),
                LadderSegment(3, 0, 4),
                LadderSegment(5, 0, 4),
                LadderSegment(7, 0, 2),
                LadderSegment(7, 6, 8),
                LadderSegment(8, 6, 8),
                LadderSegment(9, 0, 2),
                LadderSegment(10, 4, 6)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(0, 2), GridCoord(2, 4)),
                TeleportPair(2, GridCoord(0, 8), GridCoord(7, 8)),
                TeleportPair(3, GridCoord(9, 2), GridCoord(7, 6))
            ),
            pressurePlates = listOf(GridCoord(8, 2), GridCoord(11, 4)),
            inactiveRoads = listOf(GridCoord(0, 8), GridCoord(2, 6)),
            secondaryPressurePlates = listOf(GridCoord(10, 4)),
            secondaryInactiveRoads = listOf(GridCoord(3, 6))
        ),

        // WORLD 2-18 (ID 38, K = 9, 5 Floors Y = 0, 2, 4, 6, 8): Double Portal Cascade 5F
        // Every single ladder segment is strictly 1 story tall! Ascending 5 floors requires chaining 3 Teleport Pairs!
        // Crossroads Start at (2, 2) with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (LEFT, LEFT, RIGHT, UP, RIGHT, UP, RIGHT, DOWN, RIGHT):
        // Step 1 (LEFT): (2,2)->(1,2). Step 2 (LEFT): steps onto inactive (0,2)[O + Phantom Portal 2A] -> falls to (0,0).
        // Step 3 (RIGHT): (0,0)->(1,0)[Portal 1A] -> warps to (2,0)[Portal 1B].
        // Step 4 (UP at X=2): (2,0)->(2,2). Step 5 (RIGHT): (2,2)->(3,2). Step 6 (UP at X=3): (3,2)->(3,4).
        // Step 7 (RIGHT): (3,4)->(4,4). Step 8 (DOWN at X=4): (4,4)->(4,2). Step 9 (RIGHT): (4,2)->(5,2).
        // Playback: Step 11 Player presses (7,2)[O] so Shadow lands on (0,2)[Phantom Portal 2A] -> warps to (4,2)[Portal 2B],
        // walks to (5,2), climbs X=5 to (5,4), steps onto (6,4)[Portal 3A] -> warps to (6,6)[Portal 3B], climbs X=6 to (6,8),
        // steps onto (7,8)[M] at Step 16, climbs DOWN X=7 to (7,6)[O] at Step 17, and exits to (8,6) at Step 18!
        LevelData(
            id = 38,
            worldId = 2,
            name = "Double Portal Cascade 5F",
            subtitle = "W2-18 (5 Tầng): Thang 1 nấc & Chuỗi dịch chuyển 3 cổng lên đỉnh tháp (K = 9)",
            tutorialHint = "Gợi ý: Mọi đoạn thang ở màn này đều chỉ cao đúng 1 tầng! Từ (2, 2), hãy đi sang TRÁI 2 bước rơi qua (0, 2) xuống (0, 0), vào Cổng #1 (1, 0) ➔ (2, 0), leo lên (2, 2)->(3, 2), leo thang X=3 lên (3, 4)->(4, 4) rồi tụt thang X=4 xuống (4, 2)->(5, 2). Ở bước 11 hãy đạp công tắc (7, 2) để Bóng nối tiếp qua Cổng Ẩn #2 (0, 2) ➔ (4, 2) và Cổng #3 (6, 4) ➔ (6, 6) vọt lên đỉnh tầng 5 quét (7, 8)[Hồng] -> (7, 6)[Cam]!",
            shadowMaxSteps = 9,
            start = GridCoord(2, 2),
            goal = GridCoord(10, 2),
            roads = listOf(
                GridCoord(6, 8), GridCoord(7, 8),
                GridCoord(1, 6), GridCoord(2, 6), GridCoord(3, 6), GridCoord(6, 6), GridCoord(7, 6), GridCoord(8, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4),
                GridCoord(1, 2), GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(10, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 2),
                LadderSegment(2, 2, 4),
                LadderSegment(2, 4, 6),
                LadderSegment(3, 2, 4),
                LadderSegment(4, 0, 2),
                LadderSegment(4, 2, 4),
                LadderSegment(5, 2, 4),
                LadderSegment(6, 6, 8),
                LadderSegment(7, 0, 2),
                LadderSegment(7, 6, 8)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(0, 2), GridCoord(4, 2)),
                TeleportPair(3, GridCoord(6, 4), GridCoord(6, 6))
            ),
            pressurePlates = listOf(GridCoord(7, 2), GridCoord(7, 6)),
            inactiveRoads = listOf(GridCoord(0, 2), GridCoord(9, 2)),
            secondaryPressurePlates = listOf(GridCoord(7, 8)),
            secondaryInactiveRoads = listOf(GridCoord(8, 2))
        ),

        // WORLD 2-19 (ID 39, K = 10, 6 Floors Y = 0, 2, 4, 6, 8, 10): Six-Story Portal Labyrinth
        // 6-Floor Skyscraper where every ladder segment is 1 story tall and 3 consecutive 1-tick Fly-By bridges (M -> O -> M) guard the Goal!
        // Crossroads Start at (2, 4) on Floor 3 with 4 open moves (LEFT, RIGHT, UP, DOWN).
        // Recording (LEFT, LEFT, RIGHT, UP, RIGHT, UP, RIGHT, DOWN, RIGHT, RIGHT):
        // Step 1 (LEFT): (2,4)->(1,4). Step 2 (LEFT): steps onto inactive (0,4)[O + Phantom Portal 2A] -> falls to (0,0).
        // Step 3 (RIGHT): (0,0)->(1,0)[Portal 1A] -> warps to (2,0)[Portal 1B].
        // Step 4 (UP at X=2): (2,0)->(2,2). Step 5 (RIGHT): (2,2)->(3,2). Step 6 (UP at X=3): (3,2)->(3,4).
        // Step 7 (RIGHT): (3,4)->(4,4). Step 8 (DOWN at X=4): (4,4)->(4,2). Steps 9-10 (RIGHT, RIGHT): (4,2)->(5,2)->(6,2).
        // Playback: Step 12 Player presses (8,2)[O] so Shadow lands on (0,4)[Phantom Portal 2A] -> warps to (3,6)[Portal 2B],
        // walks to (4,6), climbs X=4 to (4,8), steps onto (5,8)[Portal 3A] -> warps to (6,8)[Portal 3B], climbs X=6 to Floor 6 (6,10),
        // and sweeps (7,10)[M] -> (7,8)[O] -> (8,8)[M] -> (9,8) while Player crosses (9,6)[M] -> (10,6)[O] -> (11,6)[M] -> (12,6)[GOAL]!
        LevelData(
            id = 39,
            worldId = 2,
            name = "Six-Story Portal Labyrinth",
            subtitle = "W2-19 (6 Tầng): Đại mê cung 6 tầng & 3 nhịp cầu lướt sóng liên hoàn (K = 10)",
            tutorialHint = "Gợi ý: Từ tâm tầng 3 (2, 4), hãy sang TRÁI 2 bước rơi qua (0, 4) xuống đáy (0, 0), vào Cổng #1 (1, 0) ➔ (2, 0), leo bậc thang 1 tầng X=2 và X=3 lên (3, 4)->(4, 4), rồi tụt thang X=4 xuống (4, 2)->(6, 2). Ở bước 12 hãy đạp công tắc (8, 2) để phóng Bóng qua Cổng Ẩn #2 (0, 4) ➔ (3, 6) và Cổng #3 (5, 8) ➔ (6, 8) lên đỉnh tầng 6 quét 3 công tắc (7, 10)[Hồng] -> (7, 8)[Cam] -> (8, 8)[Hồng]!",
            shadowMaxSteps = 10,
            start = GridCoord(2, 4),
            goal = GridCoord(12, 6),
            roads = listOf(
                GridCoord(6, 10), GridCoord(7, 10),
                GridCoord(4, 8), GridCoord(5, 8), GridCoord(6, 8), GridCoord(7, 8), GridCoord(8, 8), GridCoord(9, 8),
                GridCoord(2, 6), GridCoord(3, 6), GridCoord(4, 6), GridCoord(8, 6), GridCoord(12, 6),
                GridCoord(1, 4), GridCoord(2, 4), GridCoord(3, 4), GridCoord(4, 4), GridCoord(5, 4), GridCoord(6, 4), GridCoord(8, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2), GridCoord(8, 2),
                GridCoord(0, 0), GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0), GridCoord(8, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 2),
                LadderSegment(2, 2, 4),
                LadderSegment(2, 4, 6),
                LadderSegment(3, 2, 4),
                LadderSegment(3, 4, 6),
                LadderSegment(4, 2, 4),
                LadderSegment(4, 6, 8),
                LadderSegment(5, 0, 2),
                LadderSegment(5, 2, 4),
                LadderSegment(6, 2, 4),
                LadderSegment(6, 8, 10),
                LadderSegment(7, 8, 10),
                LadderSegment(8, 0, 6)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 0), GridCoord(2, 0)),
                TeleportPair(2, GridCoord(0, 4), GridCoord(3, 6)),
                TeleportPair(3, GridCoord(5, 8), GridCoord(6, 8))
            ),
            pressurePlates = listOf(GridCoord(8, 2), GridCoord(7, 8)),
            inactiveRoads = listOf(GridCoord(0, 4), GridCoord(10, 6)),
            secondaryPressurePlates = listOf(GridCoord(7, 10), GridCoord(8, 8)),
            secondaryInactiveRoads = listOf(GridCoord(9, 6), GridCoord(11, 6))
        ),

        // WORLD 2-20 (ID 40, K = 10, 6 Floors Y = 0, 2, 4, 6, 8, 10): Quantum Horizon Finale 6F
        // Ultimate 6-Floor Finale! Start on Floor 6 Penthouse Crossroads (3, 10) with 3 open moves (LEFT, RIGHT, DOWN).
        // Recording (LEFT, LEFT, RIGHT, DOWN, RIGHT, DOWN, LEFT, RIGHT, UP, RIGHT):
        // Step 1 (LEFT): (3,10)->(2,10). Step 2 (LEFT): steps onto inactive (1,10)[O + Phantom Portal 2A] -> falls to (1,6)[Portal 1A] -> warps to (2,4)[Portal 1B]!
        // Step 3 (RIGHT): (2,4)->(3,4). Step 4 (DOWN at X=3): (3,4)->(3,2). Step 5 (RIGHT): (3,2)->(4,2).
        // Step 6 (DOWN at X=4): (4,2)->(4,0). Step 7 (LEFT): (4,0)->(3,0). Step 8 (RIGHT): (3,0)->(4,0).
        // Step 9 (UP at X=4): (4,0)->(4,2). Step 10 (RIGHT): (4,2)->(5,2).
        // Why must Player step LEFT at Step 7 on Floor 1? Because during Playback, when Shadow descends to Floor 4 (6,6) at Step 16,
        // Portal 3A (5,6) is to the LEFT of (6,6)! Shadow's Move 7 (LEFT) enters (5,6)[Portal 3A] -> warps across the gap to (7,6)[Portal 3B],
        // then sweeps (8,6)[M] -> climbs X=8 to (8,8)[O] -> exits to (9,8)!
        LevelData(
            id = 40,
            worldId = 2,
            name = "Quantum Horizon Finale 6F",
            subtitle = "W2-20 (6 Tầng - Finale): Chân trời lượng tử 6 tầng & Bước lùi cổng ngược (K = 10)",
            tutorialHint = "Gợi ý: Tuyệt đỉnh 6 tầng! Từ đỉnh (3, 10), hãy sang TRÁI 2 bước rơi qua (1, 10) xuống Cổng #1 (1, 6) ➔ (2, 4), sang (3, 4), tụt thang X=3 xuống (3, 2)->(4, 2) rồi tụt thang X=4 xuống đáy (4, 0). Tại (4, 0), hãy lùi sang TRÁI (3, 0) ở bước 7 rồi quay lại (4, 0), leo lên (4, 2) và sang (5, 2) — bước lùi TRÁI đó chính là chìa khóa để ở bước 17 Bóng bước ngược từ chân thang (6, 6) vào Cổng #3 (5, 6) ➔ nhảy qua vực sang (7, 6) quét (8, 6)[Hồng] -> (8, 8)[Cam]!",
            shadowMaxSteps = 10,
            start = GridCoord(3, 10),
            goal = GridCoord(12, 4),
            roads = listOf(
                GridCoord(2, 10), GridCoord(3, 10), GridCoord(4, 10), GridCoord(5, 10),
                GridCoord(2, 8), GridCoord(3, 8), GridCoord(5, 8), GridCoord(6, 8), GridCoord(8, 8), GridCoord(9, 8),
                GridCoord(1, 6), GridCoord(2, 6), GridCoord(5, 6), GridCoord(6, 6), GridCoord(7, 6), GridCoord(8, 6),
                GridCoord(2, 4), GridCoord(3, 4), GridCoord(7, 4), GridCoord(8, 4), GridCoord(9, 4), GridCoord(12, 4),
                GridCoord(2, 2), GridCoord(3, 2), GridCoord(4, 2), GridCoord(5, 2), GridCoord(6, 2), GridCoord(7, 2),
                GridCoord(1, 0), GridCoord(2, 0), GridCoord(3, 0), GridCoord(4, 0), GridCoord(5, 0), GridCoord(6, 0), GridCoord(7, 0)
            ),
            ladderSegments = listOf(
                LadderSegment(2, 0, 4),
                LadderSegment(2, 6, 8),
                LadderSegment(3, 8, 10),
                LadderSegment(3, 2, 4),
                LadderSegment(4, 0, 2),
                LadderSegment(5, 8, 10),
                LadderSegment(6, 0, 2),
                LadderSegment(6, 6, 8),
                LadderSegment(7, 0, 6),
                LadderSegment(8, 6, 8)
            ),
            teleports = listOf(
                TeleportPair(1, GridCoord(1, 6), GridCoord(2, 4)),
                TeleportPair(2, GridCoord(1, 10), GridCoord(4, 10)),
                TeleportPair(3, GridCoord(5, 6), GridCoord(7, 6))
            ),
            pressurePlates = listOf(GridCoord(7, 2), GridCoord(8, 8)),
            inactiveRoads = listOf(GridCoord(1, 10), GridCoord(11, 4)),
            secondaryPressurePlates = listOf(GridCoord(8, 6)),
            secondaryInactiveRoads = listOf(GridCoord(10, 4))
        )
    )
}
