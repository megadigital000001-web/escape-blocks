package com.example.engine

import com.example.model.*
import java.util.ArrayDeque
import kotlin.random.Random

object LevelGenerator {

    val STATIC_CLASSIC_LEVELS: List<LevelData> = listOf(
        // Level 1
        LevelData(
            level = 1,
            maxMoves = 10,
            minMoves = 2,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 4, 0, 3, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE)
            )
        ),
        // Level 2
        LevelData(
            level = 2,
            maxMoves = 14,
            minMoves = 8,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 0, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(3, 0, 4, 3, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(4, 3, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(5, 1, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(6, 0, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(7, 2, 1, 3, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN)
            )
        ),
        // Level 3
        LevelData(
            level = 3,
            maxMoves = 16,
            minMoves = 8,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 1, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 1, 1, 3, Direction.H, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(3, 5, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(4, 4, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(5, 3, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(6, 1, 4, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(7, 3, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(8, 0, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE)
            )
        ),
        // Level 4
        LevelData(
            level = 4,
            maxMoves = 18,
            minMoves = 10,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 5, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(3, 0, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(4, 2, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(5, 3, 0, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(6, 0, 1, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(7, 3, 1, 3, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(8, 1, 4, 3, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(9, 4, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE)
            )
        ),
        // Level 5
        LevelData(
            level = 5,
            maxMoves = 20,
            minMoves = 12,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 1, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 3, 4, 3, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(3, 1, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(4, 3, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(5, 4, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(6, 2, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(7, 3, 5, 3, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(8, 1, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(9, 0, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(10, 4, 0, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE)
            )
        ),
        // Level 6
        LevelData(
            level = 6,
            maxMoves = 22,
            minMoves = 14,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 1, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 0, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(3, 4, 4, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(4, 4, 5, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(5, 2, 3, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(6, 3, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(7, 4, 1, 2, Direction.H, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(8, 1, 1, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(9, 5, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(10, 3, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(11, 0, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE)
            )
        ),
        // Level 7
        LevelData(
            level = 7,
            maxMoves = 22,
            minMoves = 14,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 3, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(3, 1, 4, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(4, 0, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(5, 2, 0, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(6, 0, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(7, 5, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(8, 0, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(9, 2, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(10, 3, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(11, 3, 4, 3, Direction.H, BlockType.OBSTACLE, BlockColor.ORANGE)
            )
        ),
        // Level 8
        LevelData(
            level = 8,
            maxMoves = 24,
            minMoves = 16,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 4, 1, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(3, 0, 3, 3, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(4, 1, 3, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(5, 3, 5, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(6, 3, 1, 3, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(7, 4, 0, 2, Direction.H, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(8, 2, 3, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(9, 1, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(10, 5, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(11, 2, 0, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(12, 3, 4, 2, Direction.H, BlockType.OBSTACLE, BlockColor.GREEN)
            )
        ),
        // Level 9
        LevelData(
            level = 9,
            maxMoves = 24,
            minMoves = 16,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 2, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(3, 1, 3, 2, Direction.H, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(4, 4, 2, 3, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(5, 0, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(6, 3, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(7, 3, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(8, 0, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(9, 5, 2, 3, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(10, 2, 1, 2, Direction.H, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(11, 2, 0, 3, Direction.H, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(12, 4, 5, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL)
            )
        ),
        // Level 10
        LevelData(
            level = 10,
            maxMoves = 26,
            minMoves = 18,
            gridSize = 6,
            blocks = listOf(
                BlockData(1, 0, 2, 2, Direction.H, BlockType.TARGET, BlockColor.RED),
                BlockData(2, 2, 4, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(3, 0, 3, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(4, 4, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(5, 3, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(6, 0, 0, 2, Direction.V, BlockType.OBSTACLE, BlockColor.ORANGE),
                BlockData(7, 4, 1, 2, Direction.H, BlockType.OBSTACLE, BlockColor.TEAL),
                BlockData(8, 1, 4, 2, Direction.V, BlockType.OBSTACLE, BlockColor.BLUE),
                BlockData(9, 5, 3, 2, Direction.V, BlockType.OBSTACLE, BlockColor.GREEN),
                BlockData(10, 3, 2, 2, Direction.V, BlockType.OBSTACLE, BlockColor.PURPLE),
                BlockData(11, 2, 5, 3, Direction.H, BlockType.OBSTACLE, BlockColor.ORANGE)
            )
        )
    )

    val STATIC_SCREW_LEVELS: List<LevelData> = listOf(
        LevelData(
            level = 1,
            maxMoves = 15,
            minMoves = 4,
            gridSize = 8,
            gates = listOf(
                ScrewGate(GateSide.LEFT, 2, BlockColor.RED),
                ScrewGate(GateSide.BOTTOM, 4, BlockColor.GREEN)
            ),
            blocks = listOf(
                BlockData(id = 101, x = 2, y = 2, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.RED),
                BlockData(id = 102, x = 4, y = 3, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.GREEN)
            )
        ),
        LevelData(
            level = 2,
            maxMoves = 25,
            minMoves = 8,
            gridSize = 8,
            gates = listOf(
                ScrewGate(GateSide.RIGHT, 1, BlockColor.TEAL),
                ScrewGate(GateSide.BOTTOM, 2, BlockColor.BLUE),
                ScrewGate(GateSide.LEFT, 4, BlockColor.ORANGE)
            ),
            blocks = listOf(
                BlockData(id = 101, x = 2, y = 1, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.TEAL),
                BlockData(id = 102, x = 2, y = 2, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.BLUE),
                BlockData(id = 103, x = 3, y = 4, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.ORANGE)
            )
        ),
        LevelData(
            level = 3,
            maxMoves = 35,
            minMoves = 12,
            gridSize = 8,
            gates = listOf(
                ScrewGate(GateSide.RIGHT, 2, BlockColor.RED),
                ScrewGate(GateSide.TOP, 3, BlockColor.TEAL),
                ScrewGate(GateSide.LEFT, 3, BlockColor.ORANGE),
                ScrewGate(GateSide.BOTTOM, 1, BlockColor.BLUE)
            ),
            blocks = listOf(
                BlockData(id = 101, x = 1, y = 2, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.RED),
                BlockData(id = 102, x = 3, y = 1, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.TEAL),
                BlockData(id = 103, x = 2, y = 3, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.ORANGE),
                BlockData(id = 104, x = 1, y = 4, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.BLUE)
            )
        ),
        LevelData(
            level = 4,
            maxMoves = 45,
            minMoves = 18,
            gridSize = 8,
            gates = listOf(
                ScrewGate(GateSide.RIGHT, 1, BlockColor.PURPLE),
                ScrewGate(GateSide.TOP, 3, BlockColor.GREEN),
                ScrewGate(GateSide.LEFT, 3, BlockColor.ORANGE),
                ScrewGate(GateSide.BOTTOM, 1, BlockColor.RED),
                ScrewGate(GateSide.BOTTOM, 4, BlockColor.TEAL)
            ),
            blocks = listOf(
                BlockData(id = 101, x = 0, y = 1, size = 3, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.PURPLE),
                BlockData(id = 102, x = 3, y = 1, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.GREEN),
                BlockData(id = 103, x = 2, y = 3, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.ORANGE),
                BlockData(id = 104, x = 1, y = 3, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.RED),
                BlockData(id = 105, x = 4, y = 3, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.TEAL)
            )
        ),
        LevelData(
            level = 5,
            maxMoves = 55,
            minMoves = 25,
            gridSize = 8,
            gates = listOf(
                ScrewGate(GateSide.RIGHT, 1, BlockColor.RED),
                ScrewGate(GateSide.TOP, 3, BlockColor.BLUE),
                ScrewGate(GateSide.LEFT, 3, BlockColor.GREEN),
                ScrewGate(GateSide.BOTTOM, 4, BlockColor.ORANGE),
                ScrewGate(GateSide.RIGHT, 5, BlockColor.PURPLE),
                ScrewGate(GateSide.TOP, 0, BlockColor.TEAL)
            ),
            blocks = listOf(
                BlockData(id = 101, x = 1, y = 1, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.RED),
                BlockData(id = 102, x = 3, y = 1, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.BLUE),
                BlockData(id = 103, x = 1, y = 3, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.GREEN),
                BlockData(id = 104, x = 4, y = 3, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.ORANGE),
                BlockData(id = 105, x = 3, y = 5, size = 2, dir = Direction.H, type = BlockType.COLOR, color = BlockColor.PURPLE),
                BlockData(id = 106, x = 0, y = 2, size = 2, dir = Direction.V, type = BlockType.COLOR, color = BlockColor.TEAL)
            )
        )
    )

    private val obstacleColors = listOf(
        BlockColor.ORANGE,
        BlockColor.TEAL,
        BlockColor.BLUE,
        BlockColor.GREEN,
        BlockColor.PURPLE
    )

    fun hasBoardOverlap(blocks: List<BlockData>, gridSize: Int = 6): Boolean {
        val occupied = BooleanArray(gridSize * gridSize)
        for (b in blocks) {
            for (k in 0 until b.size) {
                val cx = if (b.dir == Direction.H) b.x + k else b.x
                val cy = if (b.dir == Direction.V) b.y + k else b.y
                if (cx < 0 || cx >= gridSize || cy < 0 || cy >= gridSize) return true
                val idx = cy * gridSize + cx
                if (occupied[idx]) return true
                occupied[idx] = true
            }
        }
        return false
    }

    fun getConstraints(
        block: BlockData,
        blocks: List<BlockData>,
        isGhost: Boolean = false,
        gridSize: Int = 6
    ): Constraints {
        var minGrid = 0
        var maxGrid = gridSize - block.size

        if (block.dir == Direction.H) {
            val obstaclesLeft = mutableListOf<Int>()
            val obstaclesRight = mutableListOf<Int>()

            for (b in blocks) {
                if (b.id == block.id) continue
                val bMinY = b.y
                val bMaxY = if (b.dir == Direction.V) b.y + b.size - 1 else b.y

                if (block.y in bMinY..bMaxY) {
                    val bMinX = b.x
                    val bMaxX = if (b.dir == Direction.H) b.x + b.size - 1 else b.x

                    if (bMaxX < block.x) {
                        obstaclesLeft.add(bMaxX + 1)
                    } else if (bMinX > block.x) {
                        obstaclesRight.add(bMinX - block.size)
                    }
                }
            }

            if (obstaclesLeft.isNotEmpty()) {
                obstaclesLeft.sortDescending()
                minGrid = if (isGhost && obstaclesLeft.size > 1) obstaclesLeft[1] else if (isGhost) 0 else obstaclesLeft[0]
            }

            if (obstaclesRight.isNotEmpty()) {
                obstaclesRight.sort()
                maxGrid = if (isGhost && obstaclesRight.size > 1) obstaclesRight[1] else if (isGhost) gridSize - block.size else obstaclesRight[0]
            }
        } else {
            val obstaclesAbove = mutableListOf<Int>()
            val obstaclesBelow = mutableListOf<Int>()

            for (b in blocks) {
                if (b.id == block.id) continue
                val bMinX = b.x
                val bMaxX = if (b.dir == Direction.H) b.x + b.size - 1 else b.x

                if (block.x in bMinX..bMaxX) {
                    val bMinY = b.y
                    val bMaxY = if (b.dir == Direction.V) b.y + b.size - 1 else b.y

                    if (bMaxY < block.y) {
                        obstaclesAbove.add(bMaxY + 1)
                    } else if (bMinY > block.y) {
                        obstaclesBelow.add(bMinY - block.size)
                    }
                }
            }

            if (obstaclesAbove.isNotEmpty()) {
                obstaclesAbove.sortDescending()
                minGrid = if (isGhost && obstaclesAbove.size > 1) obstaclesAbove[1] else if (isGhost) 0 else obstaclesAbove[0]
            }

            if (obstaclesBelow.isNotEmpty()) {
                obstaclesBelow.sort()
                maxGrid = if (isGhost && obstaclesBelow.size > 1) obstaclesBelow[1] else if (isGhost) gridSize - block.size else obstaclesBelow[0]
            }
        }

        return Constraints(
            minGrid = minGrid,
            maxGrid = maxGrid,
            minX = if (block.dir == Direction.H) minGrid else block.x,
            maxX = if (block.dir == Direction.H) maxGrid else block.x,
            minY = if (block.dir == Direction.V) minGrid else block.y,
            maxY = if (block.dir == Direction.V) maxGrid else block.y
        )
    }

    fun getScrewConstraints(
        block: BlockData,
        blocks: List<BlockData>,
        gridSize: Int = 8,
        gates: List<ScrewGate> = emptyList(),
        isScrambling: Boolean = false
    ): Constraints {
        val blockW = if (block.dir == Direction.H) block.size else 1
        val blockH = if (block.dir == Direction.V) block.size else 1

        var minX = 0
        var maxX = gridSize - blockW
        var minY = 0
        var maxY = gridSize - blockH

        for (other in blocks) {
            if (other.id == block.id) continue

            val otherW = if (other.dir == Direction.H) other.size else 1
            val otherH = if (other.dir == Direction.V) other.size else 1

            if (other.y <= block.y + blockH - 1 && other.y + otherH - 1 >= block.y) {
                if (other.x > block.x) {
                    maxX = minOf(maxX, other.x - blockW)
                } else if (other.x < block.x) {
                    minX = maxOf(minX, other.x + otherW)
                }
            }

            if (other.x <= block.x + blockW - 1 && other.x + otherW - 1 >= block.x) {
                if (other.y > block.y) {
                    maxY = minOf(maxY, other.y - blockH)
                } else if (other.y < block.y) {
                    minY = maxOf(minY, other.y + otherH)
                }
            }
        }

        if (block.type == BlockType.COLOR && !isScrambling) {
            if (minX == 0 && block.dir == Direction.H) {
                val hasLeftGate = gates.any { g ->
                    g.side == GateSide.LEFT && g.color == block.color && g.index in block.y..(block.y + blockH - 1)
                }
                if (hasLeftGate) minX = -block.size
            }
            if (maxX == gridSize - blockW && block.dir == Direction.H) {
                val hasRightGate = gates.any { g ->
                    g.side == GateSide.RIGHT && g.color == block.color && g.index in block.y..(block.y + blockH - 1)
                }
                if (hasRightGate) maxX = gridSize
            }
            if (minY == 0 && block.dir == Direction.V) {
                val hasTopGate = gates.any { g ->
                    g.side == GateSide.TOP && g.color == block.color && g.index in block.x..(block.x + blockW - 1)
                }
                if (hasTopGate) minY = -block.size
            }
            if (maxY == gridSize - blockH && block.dir == Direction.V) {
                val hasBottomGate = gates.any { g ->
                    g.side == GateSide.BOTTOM && g.color == block.color && g.index in block.x..(block.x + blockW - 1)
                }
                if (hasBottomGate) maxY = gridSize
            }
        }

        return Constraints(
            minX = minX,
            maxX = maxX,
            minY = minY,
            maxY = maxY,
            minGrid = if (block.dir == Direction.H) minX else minY,
            maxGrid = if (block.dir == Direction.H) maxX else maxY
        )
    }

    fun solve(blocks: List<BlockData>, maxIterations: Int = 15000): Int {
        if (hasBoardOverlap(blocks, 6)) return -1
        val targetIndex = blocks.indexOfFirst { it.type == BlockType.TARGET }
        if (targetIndex < 0) return -1

        val n = blocks.size
        val initialState = blocks.map { if (it.dir == Direction.H) it.x else it.y }.toIntArray()
        val isH = blocks.map { it.dir == Direction.H }.toBooleanArray()
        val fixedCoord = blocks.map { if (it.dir == Direction.H) it.y else it.x }.toIntArray()
        val sizes = blocks.map { it.size }.toIntArray()

        val queue = ArrayDeque<Pair<IntArray, Int>>()
        queue.add(initialState to 0)

        val visited = HashSet<String>()
        visited.add(initialState.joinToString(","))

        val grid = IntArray(36)
        var iterations = 0

        while (queue.isNotEmpty() && iterations < maxIterations) {
            iterations++
            val (state, depth) = queue.poll() ?: break

            if (state[targetIndex] >= 4) return depth

            grid.fill(-1)
            for (i in 0 until n) {
                val pos = state[i]
                val sz = sizes[i]
                if (isH[i]) {
                    val rowOff = fixedCoord[i] * 6
                    for (k in 0 until sz) grid[rowOff + pos + k] = i
                } else {
                    val col = fixedCoord[i]
                    for (k in 0 until sz) grid[(pos + k) * 6 + col] = i
                }
            }

            for (i in 0 until n) {
                val pos = state[i]
                val sz = sizes[i]
                val fc = fixedCoord[i]

                if (isH[i]) {
                    val rowOff = fc * 6
                    for (p in (pos - 1) downTo 0) {
                        if (grid[rowOff + p] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) queue.add(next to (depth + 1))
                    }
                    for (p in (pos + 1)..(6 - sz)) {
                        if (grid[rowOff + p + sz - 1] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) queue.add(next to (depth + 1))
                    }
                } else {
                    for (p in (pos - 1) downTo 0) {
                        if (grid[p * 6 + fc] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) queue.add(next to (depth + 1))
                    }
                    for (p in (pos + 1)..(6 - sz)) {
                        if (grid[(p + sz - 1) * 6 + fc] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) queue.add(next to (depth + 1))
                    }
                }
            }
        }
        return -1
    }

    fun getBestNextMove(blocks: List<BlockData>, maxIterations: Int = 10000): HintMove? {
        if (hasBoardOverlap(blocks, 6)) return null
        val targetIndex = blocks.indexOfFirst { it.type == BlockType.TARGET }
        if (targetIndex < 0) return null

        val n = blocks.size
        val initialState = blocks.map { if (it.dir == Direction.H) it.x else it.y }.toIntArray()
        val isH = blocks.map { it.dir == Direction.H }.toBooleanArray()
        val fixedCoord = blocks.map { if (it.dir == Direction.H) it.y else it.x }.toIntArray()
        val sizes = blocks.map { it.size }.toIntArray()

        if (initialState[targetIndex] >= 4) return null

        data class BfsNode(val state: IntArray, val firstIdx: Int, val firstPos: Int)
        val queue = ArrayDeque<BfsNode>()
        queue.add(BfsNode(initialState, -1, -1))

        val visited = HashSet<String>()
        visited.add(initialState.joinToString(","))

        val grid = IntArray(36)
        var iterations = 0

        while (queue.isNotEmpty() && iterations < maxIterations) {
            iterations++
            val node = queue.poll() ?: break
            val state = node.state

            if (state[targetIndex] >= 4 && node.firstIdx >= 0) {
                val b = blocks[node.firstIdx]
                val toX = if (b.dir == Direction.H) node.firstPos else b.x
                val toY = if (b.dir == Direction.V) node.firstPos else b.y
                val direction = if (b.dir == Direction.H) {
                    if (toX < b.x) HintDirection.LEFT else HintDirection.RIGHT
                } else {
                    if (toY < b.y) HintDirection.UP else HintDirection.DOWN
                }
                return HintMove(blockId = b.id, direction = direction, toX = toX, toY = toY)
            }

            grid.fill(-1)
            for (i in 0 until n) {
                val pos = state[i]
                val sz = sizes[i]
                if (isH[i]) {
                    val rowOff = fixedCoord[i] * 6
                    for (k in 0 until sz) grid[rowOff + pos + k] = i
                } else {
                    val col = fixedCoord[i]
                    for (k in 0 until sz) grid[(pos + k) * 6 + col] = i
                }
            }

            for (i in 0 until n) {
                val pos = state[i]
                val sz = sizes[i]
                val fc = fixedCoord[i]

                if (isH[i]) {
                    val rowOff = fc * 6
                    for (p in (pos - 1) downTo 0) {
                        if (grid[rowOff + p] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) {
                            queue.add(
                                BfsNode(
                                    state = next,
                                    firstIdx = if (node.firstIdx >= 0) node.firstIdx else i,
                                    firstPos = if (node.firstIdx >= 0) node.firstPos else p
                                )
                            )
                        }
                    }
                    for (p in (pos + 1)..(6 - sz)) {
                        if (grid[rowOff + p + sz - 1] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) {
                            queue.add(
                                BfsNode(
                                    state = next,
                                    firstIdx = if (node.firstIdx >= 0) node.firstIdx else i,
                                    firstPos = if (node.firstIdx >= 0) node.firstPos else p
                                )
                            )
                        }
                    }
                } else {
                    for (p in (pos - 1) downTo 0) {
                        if (grid[p * 6 + fc] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) {
                            queue.add(
                                BfsNode(
                                    state = next,
                                    firstIdx = if (node.firstIdx >= 0) node.firstIdx else i,
                                    firstPos = if (node.firstIdx >= 0) node.firstPos else p
                                )
                            )
                        }
                    }
                    for (p in (pos + 1)..(6 - sz)) {
                        if (grid[(p + sz - 1) * 6 + fc] != -1) break
                        val next = state.clone()
                        next[i] = p
                        val key = next.joinToString(",")
                        if (visited.add(key)) {
                            queue.add(
                                BfsNode(
                                    state = next,
                                    firstIdx = if (node.firstIdx >= 0) node.firstIdx else i,
                                    firstPos = if (node.firstIdx >= 0) node.firstPos else p
                                )
                            )
                        }
                    }
                }
            }
        }
        return null
    }

    fun generateLevel(levelNum: Int): LevelData {
        val margin = maxOf(3, 6 - (levelNum - 1) / 12)
        if (levelNum <= STATIC_CLASSIC_LEVELS.size) {
            val base = STATIC_CLASSIC_LEVELS[levelNum - 1]
            val copied = base.blocks.map { it.copyBlock() }
            val solved = solve(copied)
            val minM = if (solved > 0) solved else base.minMoves
            return base.copy(
                blocks = copied,
                minMoves = minM,
                maxMoves = minM + maxOf(4, margin)
            )
        }

        val rng = Random(levelNum * 99991L + 12345L)
        val targetDifficulty = minOf(7 + ((levelNum - 1 - STATIC_CLASSIC_LEVELS.size) * 0.65).toInt(), 18)
        var bestBlocks = listOf<BlockData>()
        var bestMoves = -1

        for (tries in 0 until 80) {
            val blocks = mutableListOf<BlockData>()
            blocks.add(BlockData(id = 1, x = 4, y = 2, size = 2, dir = Direction.H, type = BlockType.TARGET, color = BlockColor.RED))
            val numObstacles = minOf(12, 8 + (levelNum - 1 - STATIC_CLASSIC_LEVELS.size) / 5)

            for (i in 0 until numObstacles) {
                var attempts = 0
                while (attempts < 20) {
                    attempts++
                    val size = if (rng.nextFloat() > 0.72f) 3 else 2
                    val dir = if (rng.nextFloat() > 0.45f) Direction.V else Direction.H
                    val maxXPos = if (dir == Direction.H) 6 - size else 5
                    val maxYPos = if (dir == Direction.V) 6 - size else 5
                    val x = rng.nextInt(0, maxXPos + 1)
                    val y = rng.nextInt(0, maxYPos + 1)

                    if (y == 2 && dir == Direction.H) continue
                    if (dir == Direction.V && x >= 4 && y <= 2 && y + size - 1 >= 2) continue

                    var overlap = false
                    for (b in blocks) {
                        val bMinX = b.x
                        val bMaxX = if (b.dir == Direction.H) b.x + b.size - 1 else b.x
                        val bMinY = b.y
                        val bMaxY = if (b.dir == Direction.V) b.y + b.size - 1 else b.y

                        val newMinX = x
                        val newMaxX = if (dir == Direction.H) x + size - 1 else x
                        val newMinY = y
                        val newMaxY = if (dir == Direction.V) y + size - 1 else y

                        if (!(newMaxX < bMinX || newMinX > bMaxX || newMaxY < bMinY || newMinY > bMaxY)) {
                            overlap = true
                            break
                        }
                    }

                    if (!overlap) {
                        blocks.add(
                            BlockData(
                                id = i + 2,
                                x = x,
                                y = y,
                                size = size,
                                dir = dir,
                                type = BlockType.OBSTACLE,
                                color = obstacleColors[(i + levelNum + tries) % obstacleColors.size]
                            )
                        )
                        break
                    }
                }
            }

            val shuffleSteps = 90 + minOf(levelNum, 30) * 2
            for (s in 0 until shuffleSteps) {
                val allMoves = mutableListOf<Pair<Int, Int>>()
                for (b in blocks) {
                    val c = getConstraints(b, blocks, isGhost = false, gridSize = 6)
                    val curr = if (b.dir == Direction.H) b.x else b.y
                    for (pos in c.minGrid..c.maxGrid) {
                        if (pos != curr) {
                            val weight = if (b.type == BlockType.TARGET && pos < curr) 5 else 1
                            repeat(weight) { allMoves.add(b.id to pos) }
                        }
                    }
                }

                if (allMoves.isNotEmpty()) {
                    val move = allMoves[rng.nextInt(allMoves.size)]
                    val block = blocks.first { it.id == move.first }
                    if (block.dir == Direction.H) block.x = move.second else block.y = move.second
                }
            }

            val target = blocks.first { it.type == BlockType.TARGET }
            val hasExitBlocker = blocks.any { b ->
                b.dir == Direction.V && b.x >= target.x + target.size && b.y <= 2 && b.y + b.size - 1 >= 2
            }
            if (target.x <= 2 && hasExitBlocker && !hasBoardOverlap(blocks, 6)) {
                val moves = solve(blocks, 15000)
                if (moves > bestMoves) {
                    bestMoves = moves
                    bestBlocks = blocks.map { it.copyBlock() }
                }
                if (bestMoves >= targetDifficulty) break
            }
        }

        if (bestMoves < 3 || bestBlocks.size < 3 || hasBoardOverlap(bestBlocks, 6)) {
            val fallbackIdx = 2 + ((levelNum - 1) % (STATIC_CLASSIC_LEVELS.size - 2))
            val fallbackBlocks = STATIC_CLASSIC_LEVELS[fallbackIdx].blocks.map { it.copyBlock() }
            val solved = solve(fallbackBlocks)
            val minM = if (solved > 0) solved else 6
            return LevelData(
                level = levelNum,
                blocks = fallbackBlocks,
                maxMoves = minM + margin,
                minMoves = minM,
                gridSize = 6
            )
        }

        return LevelData(
            level = levelNum,
            blocks = bestBlocks,
            maxMoves = bestMoves + margin,
            minMoves = bestMoves,
            gridSize = 6
        )
    }

    fun generateScrewLevel(levelNum: Int, gridSize: Int = 8): LevelData {
        if (levelNum <= STATIC_SCREW_LEVELS.size) {
            val base = STATIC_SCREW_LEVELS[levelNum - 1]
            return base.copy(
                blocks = base.blocks.map { it.copyBlock() }
            )
        }

        val rng = Random(levelNum * 4321L + 8888L)
        val allColors = BlockColor.entries.toMutableList()
        allColors.shuffle(rng)

        val numUniqueColors = when {
            levelNum > 15 -> 4
            levelNum > 8 -> 3
            else -> 2
        }.coerceAtMost(allColors.size)

        val tilesPerColor = 3
        val blocks = mutableListOf<BlockData>()
        val gates = mutableListOf<ScrewGate>()
        val usedGatePositions = HashSet<String>()

        val sides = listOf(GateSide.LEFT, GateSide.RIGHT, GateSide.TOP, GateSide.BOTTOM)

        for (c in 0 until numUniqueColors) {
            val color = allColors[c]
            var placedGate = false
            for (attempt in 0 until 50) {
                val side = sides[rng.nextInt(sides.size)]
                val index = 1 + rng.nextInt(gridSize - 2)
                val key = "$side-$index"
                if (usedGatePositions.add(key)) {
                    gates.add(ScrewGate(side, index, color))
                    placedGate = true
                    break
                }
            }
            if (!placedGate) {
                gates.add(ScrewGate(GateSide.LEFT, 1 + (c % (gridSize - 2)), color))
            }
        }

        fun hasOverlap(b1: BlockData, b2: BlockData): Boolean {
            val b1W = if (b1.dir == Direction.H) b1.size else 1
            val b1H = if (b1.dir == Direction.V) b1.size else 1
            val b2W = if (b2.dir == Direction.H) b2.size else 1
            val b2H = if (b2.dir == Direction.V) b2.size else 1

            return !(b2.x + b2W <= b1.x ||
                    b2.x >= b1.x + b1W ||
                    b2.y + b2H <= b1.y ||
                    b2.y >= b1.y + b1H)
        }

        var blockIdCounter = 200

        for (gate in gates) {
            var placedCount = 0
            for (attempt in 0 until 400) {
                if (placedCount >= tilesPerColor) break
                val size = if (rng.nextFloat() < 0.6f) 2 else 3
                val dir = if (rng.nextBoolean()) Direction.H else Direction.V

                val maxValX = gridSize - (if (dir == Direction.H) size else 1)
                val maxValY = gridSize - (if (dir == Direction.V) size else 1)

                val x = rng.nextInt(0, maxValX + 1)
                val y = rng.nextInt(0, maxValY + 1)

                val newBlock = BlockData(
                    id = blockIdCounter++,
                    x = x,
                    y = y,
                    size = size,
                    dir = dir,
                    type = BlockType.COLOR,
                    color = gate.color
                )

                if (blocks.none { hasOverlap(newBlock, it) }) {
                    blocks.add(newBlock)
                    placedCount++
                }
            }
        }

        val numObstacles = minOf(6, 2 + levelNum / 5)
        for (i in 0 until numObstacles) {
            for (attempt in 0 until 200) {
                val size = if (rng.nextFloat() < 0.7f) 2 else 3
                val dir = if (rng.nextBoolean()) Direction.H else Direction.V

                val maxValX = gridSize - (if (dir == Direction.H) size else 1)
                val maxValY = gridSize - (if (dir == Direction.V) size else 1)

                val x = rng.nextInt(0, maxValX + 1)
                val y = rng.nextInt(0, maxValY + 1)

                val newBlock = BlockData(
                    id = 300 + i,
                    x = x,
                    y = y,
                    size = size,
                    dir = dir,
                    type = BlockType.OBSTACLE
                )

                if (blocks.none { hasOverlap(newBlock, it) }) {
                    blocks.add(newBlock)
                    break
                }
            }
        }

        val scrambleSteps = 200 + levelNum * 12
        for (step in 0 until scrambleSteps) {
            if (blocks.isEmpty()) break
            val b = blocks[rng.nextInt(blocks.size)]
            val c = getScrewConstraints(b, blocks, gridSize, gates, isScrambling = true)
            val validMoves = mutableListOf<Pair<Int, Int>>()

            for (xPos in c.minX..c.maxX) {
                if (xPos != b.x) validMoves.add(xPos to b.y)
            }
            for (yPos in c.minY..c.maxY) {
                if (yPos != b.y) validMoves.add(b.x to yPos)
            }

            if (validMoves.isNotEmpty()) {
                val chosen = validMoves[rng.nextInt(validMoves.size)]
                b.x = chosen.first
                b.y = chosen.second
            }
        }

        val maxMoves = 40 + levelNum * 2

        return LevelData(
            level = levelNum,
            blocks = blocks,
            gates = gates,
            maxMoves = maxMoves,
            minMoves = (maxMoves / 2.5).toInt(),
            gridSize = gridSize
        )
    }
}
