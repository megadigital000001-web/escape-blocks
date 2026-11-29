package com.example.model

enum class Direction {
    H, V
}

enum class BlockType {
    TARGET, OBSTACLE, COLOR
}

enum class BlockColor(val hex: Long, val glowHex: Long, val nameStr: String) {
    RED(0xFFFF5E5E, 0x66FF5E5E, "Red"),
    ORANGE(0xFFFFAA00, 0x66FFAA00, "Orange"),
    TEAL(0xFF00FFFF, 0x6600FFFF, "Teal"),
    BLUE(0xFF5E8EFF, 0x665E8EFF, "Blue"),
    GREEN(0xFF00FF88, 0x6600FF88, "Green"),
    PURPLE(0xFFD400FF, 0x66D400FF, "Purple")
}

enum class GateSide {
    TOP, BOTTOM, LEFT, RIGHT
}

data class ScrewGate(
    val side: GateSide,
    val index: Int,
    val color: BlockColor
)

data class BlockData(
    val id: Int,
    var x: Int,
    var y: Int,
    val size: Int,
    val dir: Direction,
    val type: BlockType,
    val color: BlockColor? = null
) {
    fun copyBlock(): BlockData = copy()
}

data class LevelData(
    val level: Int,
    val blocks: List<BlockData>,
    val maxMoves: Int,
    val minMoves: Int,
    val gates: List<ScrewGate> = emptyList(),
    val gridSize: Int = 6
)

enum class GameMode {
    CLASSIC, SCREW
}

enum class HintDirection {
    LEFT, RIGHT, UP, DOWN
}

data class HintMove(
    val blockId: Int,
    val direction: HintDirection,
    val toX: Int,
    val toY: Int
)

enum class PuppyMood {
    IDLE, HAPPY, WON
}

enum class PowerUpType(
    val title: String,
    val refillLabel: String,
    val cost: Int,
    val refillCost: Int,
    val description: String
) {
    HAMMER("Hammer", "SHATTER", 200, 30, "Break any block"),
    MOVE_BOOST("+5 Moves", "MOVE +5", 200, 30, "Get 5 more moves"),
    SHUFFLE("Shuffle", "SHUFFLE", 200, 30, "Mix up blocks"),
    GHOST("Ghost", "GHOST", 200, 30, "Move through blocks"),
    UNDO("Undo", "UNDO", 200, 30, "Go back one move")
}

data class PowerUpInventory(
    val hammer: Int = 3,
    val moveBoost: Int = 3,
    val shuffle: Int = 3,
    val ghost: Int = 3,
    val undo: Int = 3
) {
    fun countFor(type: PowerUpType): Int = when (type) {
        PowerUpType.HAMMER -> hammer
        PowerUpType.MOVE_BOOST -> moveBoost
        PowerUpType.SHUFFLE -> shuffle
        PowerUpType.GHOST -> ghost
        PowerUpType.UNDO -> undo
    }

    fun decrement(type: PowerUpType): PowerUpInventory = when (type) {
        PowerUpType.HAMMER -> copy(hammer = (hammer - 1).coerceAtLeast(0))
        PowerUpType.MOVE_BOOST -> copy(moveBoost = (moveBoost - 1).coerceAtLeast(0))
        PowerUpType.SHUFFLE -> copy(shuffle = (shuffle - 1).coerceAtLeast(0))
        PowerUpType.GHOST -> copy(ghost = (ghost - 1).coerceAtLeast(0))
        PowerUpType.UNDO -> copy(undo = (undo - 1).coerceAtLeast(0))
    }

    fun increment(type: PowerUpType, amount: Int = 1): PowerUpInventory = when (type) {
        PowerUpType.HAMMER -> copy(hammer = hammer + amount)
        PowerUpType.MOVE_BOOST -> copy(moveBoost = moveBoost + amount)
        PowerUpType.SHUFFLE -> copy(shuffle = shuffle + amount)
        PowerUpType.GHOST -> copy(ghost = ghost + amount)
        PowerUpType.UNDO -> copy(undo = undo + amount)
    }
}

data class Constraints(
    val minGrid: Int = 0,
    val maxGrid: Int = 5,
    val minX: Int = 0,
    val maxX: Int = 5,
    val minY: Int = 0,
    val maxY: Int = 5
)

data class BundleSlotBadge(
    val type: PowerUpType,
    val badge: String
)

data class ShopBundle(
    val id: String,
    val name: String,
    val coins: Int,
    val allPowerupsCount: Int = 0,
    val specificPowerups: List<PowerUpType> = emptyList(),
    val noAds: Boolean = false,
    val fullHearts: Boolean = false,
    val panelVariant: String = "blue",
    val coinPileIndex: Int = 1,
    val slotBadges: List<BundleSlotBadge> = emptyList(),
    val ribbon: String? = null,
    val accentHex: Long,
    val priceLabel: String
)

data class CoinPack(
    val id: String,
    val coins: Int,
    val coinPileIndex: Int,
    val priceLabel: String
)

data class BoardParticle(
    val id: Long,
    val normX: Float,
    val normY: Float,
    val colorHex: Long,
    val vx: Float,
    val vy: Float
)

data class HammerSmashTarget(
    val blockId: Int,
    val targetNormX: Float,
    val targetNormY: Float,
    val colorHex: Long
)

data class TimeBonusPopup(
    val id: Long,
    val text: String
)
