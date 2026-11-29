package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.GamePreferences
import com.example.engine.LevelGenerator
import com.example.engine.SoundManager
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Screen {
    SPLASH, MENU, LEVEL_SELECT, GAME, SHOP, SETTINGS
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    val soundManager = SoundManager(application)
    val preferences = GamePreferences(application)

    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _gameMode = MutableStateFlow(GameMode.CLASSIC)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    private val _currentLevel = MutableStateFlow(1)
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    private val _levelData = MutableStateFlow<LevelData?>(null)
    val levelData: StateFlow<LevelData?> = _levelData.asStateFlow()

    private val _blocks = MutableStateFlow<List<BlockData>>(emptyList())
    val blocks: StateFlow<List<BlockData>> = _blocks.asStateFlow()

    private val _movesLeft = MutableStateFlow(20)
    val movesLeft: StateFlow<Int> = _movesLeft.asStateFlow()

    private val _movesCount = MutableStateFlow(0)
    val movesCount: StateFlow<Int> = _movesCount.asStateFlow()

    private val _timerSeconds = MutableStateFlow(60)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _maxTimerSeconds = MutableStateFlow(60)
    val maxTimerSeconds: StateFlow<Int> = _maxTimerSeconds.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _isExiting = MutableStateFlow(false)
    val isExiting: StateFlow<Boolean> = _isExiting.asStateFlow()

    private val _isWon = MutableStateFlow(false)
    val isWon: StateFlow<Boolean> = _isWon.asStateFlow()

    private val _isFailed = MutableStateFlow(false)
    val isFailed: StateFlow<Boolean> = _isFailed.asStateFlow()

    private val _earnedStars = MutableStateFlow(3)
    val earnedStars: StateFlow<Int> = _earnedStars.asStateFlow()

    private val _earnedCoins = MutableStateFlow(5)
    val earnedCoins: StateFlow<Int> = _earnedCoins.asStateFlow()

    private val _puppyMood = MutableStateFlow(PuppyMood.IDLE)
    val puppyMood: StateFlow<PuppyMood> = _puppyMood.asStateFlow()

    private val _activeHint = MutableStateFlow<HintMove?>(null)
    val activeHint: StateFlow<HintMove?> = _activeHint.asStateFlow()

    private val _hintCooldown = MutableStateFlow(false)
    val hintCooldown: StateFlow<Boolean> = _hintCooldown.asStateFlow()

    private val _coins = MutableStateFlow(preferences.coins)
    val coins: StateFlow<Int> = _coins.asStateFlow()

    private val _lives = MutableStateFlow(preferences.lives)
    val lives: StateFlow<Int> = _lives.asStateFlow()

    private val _timeUntilNextLife = MutableStateFlow(0)
    val timeUntilNextLife: StateFlow<Int> = _timeUntilNextLife.asStateFlow()

    private val _powerups = MutableStateFlow(preferences.getPowerups())
    val powerups: StateFlow<PowerUpInventory> = _powerups.asStateFlow()

    private val _activePowerUp = MutableStateFlow<PowerUpType?>(null)
    val activePowerUp: StateFlow<PowerUpType?> = _activePowerUp.asStateFlow()

    private val _isGhostActive = MutableStateFlow(false)
    val isGhostActive: StateFlow<Boolean> = _isGhostActive.asStateFlow()

    private val _hammerSmashTarget = MutableStateFlow<HammerSmashTarget?>(null)
    val hammerSmashTarget: StateFlow<HammerSmashTarget?> = _hammerSmashTarget.asStateFlow()

    private val _smashingBlockId = MutableStateFlow<Int?>(null)
    val smashingBlockId: StateFlow<Int?> = _smashingBlockId.asStateFlow()

    private val _hasAdsRemoved = MutableStateFlow(preferences.hasAdsRemoved)
    val hasAdsRemoved: StateFlow<Boolean> = _hasAdsRemoved.asStateFlow()

    private val _showAdsPopup = MutableStateFlow(false)
    val showAdsPopup: StateFlow<Boolean> = _showAdsPopup.asStateFlow()

    private val _showQuitDialog = MutableStateFlow(false)
    val showQuitDialog: StateFlow<Boolean> = _showQuitDialog.asStateFlow()

    private val _showGameQuitDialog = MutableStateFlow(false)
    val showGameQuitDialog: StateFlow<Boolean> = _showGameQuitDialog.asStateFlow()

    private val _showRestartDialog = MutableStateFlow(false)
    val showRestartDialog: StateFlow<Boolean> = _showRestartDialog.asStateFlow()

    private val _showPolicyDialog = MutableStateFlow(false)
    val showPolicyDialog: StateFlow<Boolean> = _showPolicyDialog.asStateFlow()

    private val _showTermsDialog = MutableStateFlow(false)
    val showTermsDialog: StateFlow<Boolean> = _showTermsDialog.asStateFlow()

    private val _refillPowerUp = MutableStateFlow<PowerUpType?>(null)
    val refillPowerUp: StateFlow<PowerUpType?> = _refillPowerUp.asStateFlow()

    private val _isWatchingAd = MutableStateFlow(false)
    val isWatchingAd: StateFlow<Boolean> = _isWatchingAd.asStateFlow()

    private val _showTutorial = MutableStateFlow(false)
    val showTutorial: StateFlow<Boolean> = _showTutorial.asStateFlow()

    private val _tutorialStep = MutableStateFlow(0)
    val tutorialStep: StateFlow<Int> = _tutorialStep.asStateFlow()

    private val _particles = MutableStateFlow<List<BoardParticle>>(emptyList())
    val particles: StateFlow<List<BoardParticle>> = _particles.asStateFlow()

    private val _timeBonuses = MutableStateFlow<List<TimeBonusPopup>>(emptyList())
    val timeBonuses: StateFlow<List<TimeBonusPopup>> = _timeBonuses.asStateFlow()

    private val _shakeCount = MutableStateFlow(0)
    val shakeCount: StateFlow<Int> = _shakeCount.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(preferences.isSoundEnabled)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _isMusicEnabled = MutableStateFlow(preferences.isMusicEnabled)
    val isMusicEnabled: StateFlow<Boolean> = _isMusicEnabled.asStateFlow()

    private val _isHapticsEnabled = MutableStateFlow(preferences.isHapticsEnabled)
    val isHapticsEnabled: StateFlow<Boolean> = _isHapticsEnabled.asStateFlow()

    private val _masterVolume = MutableStateFlow(preferences.masterVolume)
    val masterVolume: StateFlow<Float> = _masterVolume.asStateFlow()

    private val undoStack = mutableListOf<List<BlockData>>()
    private var timerJob: Job? = null
    private var lifeTickerJob: Job? = null
    private var puppyMoodJob: Job? = null
    private var hintJob: Job? = null
    private var adsPopupJob: Job? = null

    val shopBundles: List<ShopBundle> = listOf(
        ShopBundle(
            id = "bundle_starter",
            name = "Starter Pack",
            coins = 2500,
            allPowerupsCount = 1,
            noAds = true,
            panelVariant = "gold",
            coinPileIndex = 1,
            slotBadges = listOf(
                BundleSlotBadge(PowerUpType.HAMMER, "x1"),
                BundleSlotBadge(PowerUpType.MOVE_BOOST, "x1"),
                BundleSlotBadge(PowerUpType.SHUFFLE, "x1")
            ),
            ribbon = "Popular!",
            accentHex = 0xFFFFAA00,
            priceLabel = "$1.99"
        ),
        ShopBundle(
            id = "bundle_pocket",
            name = "Pocket Bundle",
            coins = 1500,
            specificPowerups = listOf(PowerUpType.HAMMER),
            fullHearts = true,
            panelVariant = "blue",
            coinPileIndex = 1,
            slotBadges = listOf(BundleSlotBadge(PowerUpType.HAMMER, "x1")),
            accentHex = 0xFF00FFFF,
            priceLabel = "$2.99"
        ),
        ShopBundle(
            id = "bundle_small",
            name = "Small Bundle",
            coins = 3000,
            specificPowerups = listOf(PowerUpType.HAMMER, PowerUpType.MOVE_BOOST),
            fullHearts = true,
            panelVariant = "blue",
            coinPileIndex = 2,
            slotBadges = listOf(
                BundleSlotBadge(PowerUpType.HAMMER, "x1"),
                BundleSlotBadge(PowerUpType.MOVE_BOOST, "x1")
            ),
            accentHex = 0xFF00FFFF,
            priceLabel = "$4.99"
        ),
        ShopBundle(
            id = "bundle_big",
            name = "Big Bundle",
            coins = 8000,
            allPowerupsCount = 2,
            noAds = true,
            panelVariant = "blue",
            coinPileIndex = 3,
            slotBadges = listOf(
                BundleSlotBadge(PowerUpType.HAMMER, "x2"),
                BundleSlotBadge(PowerUpType.SHUFFLE, "x2"),
                BundleSlotBadge(PowerUpType.GHOST, "x2")
            ),
            accentHex = 0xFFFF5E5E,
            priceLabel = "$9.99"
        ),
        ShopBundle(
            id = "bundle_giant",
            name = "Giant Bundle",
            coins = 22000,
            allPowerupsCount = 4,
            noAds = true,
            panelVariant = "blue",
            coinPileIndex = 4,
            slotBadges = listOf(
                BundleSlotBadge(PowerUpType.HAMMER, "x4"),
                BundleSlotBadge(PowerUpType.SHUFFLE, "x4"),
                BundleSlotBadge(PowerUpType.GHOST, "x4")
            ),
            accentHex = 0xFFFF00FF,
            priceLabel = "$19.99"
        ),
        ShopBundle(
            id = "bundle_extra_large",
            name = "Extra Large Bundle",
            coins = 50000,
            allPowerupsCount = 7,
            noAds = true,
            panelVariant = "purple",
            coinPileIndex = 5,
            slotBadges = listOf(
                BundleSlotBadge(PowerUpType.HAMMER, "x7"),
                BundleSlotBadge(PowerUpType.SHUFFLE, "x7"),
                BundleSlotBadge(PowerUpType.GHOST, "x7")
            ),
            ribbon = "Best Offer!",
            accentHex = 0xFFD400FF,
            priceLabel = "$39.99"
        )
    )

    val shopCoinPacks: List<CoinPack> = listOf(
        CoinPack("coins_1000", 1000, 1, "$0.99"),
        CoinPack("coins_5000", 5000, 2, "$3.99"),
        CoinPack("coins_10000", 10000, 3, "$6.99"),
        CoinPack("coins_25000", 25000, 4, "$14.99"),
        CoinPack("coins_50000", 50000, 4, "$24.99"),
        CoinPack("coins_100000", 100000, 5, "$49.99")
    )

    init {
        soundManager.isMusicEnabled = preferences.isMusicEnabled
        soundManager.isSfxEnabled = preferences.isSoundEnabled
        soundManager.isHapticsEnabled = preferences.isHapticsEnabled
        soundManager.updateMusicVolume(preferences.masterVolume * 0.8f)
        soundManager.sfxVolume = preferences.masterVolume

        startLifeTicker()
    }

    private fun startLifeTicker() {
        lifeTickerJob?.cancel()
        lifeTickerJob = viewModelScope.launch {
            while (true) {
                val remaining = preferences.checkLifeRegeneration()
                _lives.value = preferences.lives
                _timeUntilNextLife.value = remaining
                delay(1000)
            }
        }
    }

    fun navigateTo(screen: Screen) {
        soundManager.playButtonPress()
        if (screen != Screen.GAME) {
            timerJob?.cancel()
            _isPaused.value = false
        }
        _currentScreen.value = screen
        if (screen == Screen.MENU && !preferences.hasAdsRemoved) {
            adsPopupJob?.cancel()
            adsPopupJob = viewModelScope.launch {
                delay(12000)
                if (_currentScreen.value == Screen.MENU && !_hasAdsRemoved.value) {
                    _showAdsPopup.value = true
                }
            }
        } else {
            adsPopupJob?.cancel()
        }
        if (screen == Screen.GAME || screen == Screen.MENU) {
            soundManager.playBgm()
        }
    }

    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
        soundManager.playButtonPress()
    }

    fun dismissAdsPopup() {
        soundManager.playButtonPress()
        _showAdsPopup.value = false
    }

    fun setPaused(paused: Boolean) {
        soundManager.playButtonPress()
        _isPaused.value = paused
    }

    fun startLevel(mode: GameMode, level: Int) {
        if (_lives.value <= 0) {
            soundManager.playError()
            navigateTo(Screen.SHOP)
            return
        }

        _gameMode.value = mode
        _currentLevel.value = level
        val data = if (mode == GameMode.CLASSIC) {
            LevelGenerator.generateLevel(level)
        } else {
            LevelGenerator.generateScrewLevel(level)
        }

        _levelData.value = data
        _blocks.value = data.blocks.map { it.copyBlock() }
        _movesLeft.value = data.maxMoves
        _movesCount.value = 0
        val initialSeconds = if (mode == GameMode.CLASSIC) 60 + (level - 1) * 2 else 90 + (level - 1) * 3
        _timerSeconds.value = initialSeconds
        _maxTimerSeconds.value = initialSeconds
        _isPaused.value = false
        _isExiting.value = false
        _isWon.value = false
        _isFailed.value = false
        _puppyMood.value = PuppyMood.IDLE
        _activeHint.value = null
        _hintCooldown.value = false
        _activePowerUp.value = null
        _isGhostActive.value = false
        _hammerSmashTarget.value = null
        _smashingBlockId.value = null
        _refillPowerUp.value = null
        _showRestartDialog.value = false
        _showGameQuitDialog.value = false
        _particles.value = emptyList()
        _timeBonuses.value = emptyList()

        val shouldShowTut = level == 1 && if (mode == GameMode.CLASSIC) {
            !preferences.hasCompletedClassicTutorial
        } else {
            !preferences.hasCompletedScrewTutorial
        }
        _showTutorial.value = shouldShowTut
        _tutorialStep.value = 0

        undoStack.clear()
        undoStack.add(data.blocks.map { it.copyBlock() })
        _canUndo.value = false

        if (mode == GameMode.SCREW) {
            startTimer()
        } else {
            timerJob?.cancel()
        }
        navigateTo(Screen.GAME)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (!_isWon.value && !_isFailed.value && !_isExiting.value) {
                delay(1000)
                val paused = _isPaused.value ||
                    _showTutorial.value ||
                    _refillPowerUp.value != null ||
                    _showRestartDialog.value ||
                    _showGameQuitDialog.value ||
                    _isWatchingAd.value ||
                    _currentScreen.value != Screen.GAME
                if (paused) continue

                if (_timerSeconds.value > 0) {
                    _timerSeconds.value -= 1
                    if (_timerSeconds.value in 1..10) {
                        soundManager.vibrate(20)
                    }
                }
                if (_timerSeconds.value <= 0 && !_isWon.value && !_isFailed.value) {
                    onLevelFail()
                }
            }
        }
    }

    private fun pulsePuppyHappy(durationMs: Long = 900L) {
        if (_isExiting.value || _isWon.value) return
        _puppyMood.value = PuppyMood.HAPPY
        puppyMoodJob?.cancel()
        puppyMoodJob = viewModelScope.launch {
            delay(durationMs)
            if (!_isExiting.value && !_isWon.value) {
                _puppyMood.value = PuppyMood.IDLE
            }
        }
    }

    private fun completeTutorialIfActive() {
        if (!_showTutorial.value) return
        _showTutorial.value = false
        if (_gameMode.value == GameMode.CLASSIC) {
            preferences.hasCompletedClassicTutorial = true
        } else {
            preferences.hasCompletedScrewTutorial = true
        }
    }

    fun triggerHint() {
        if (_isWon.value || _isFailed.value || _isPaused.value || _isExiting.value || _hintCooldown.value) return
        if (_gameMode.value != GameMode.CLASSIC) {
            soundManager.playError()
            return
        }
        val move = LevelGenerator.getBestNextMove(_blocks.value)
        if (move == null) {
            soundManager.playError()
            return
        }
        soundManager.playCollect()
        pulsePuppyHappy(1400L)
        _activeHint.value = move
        _hintCooldown.value = true
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(2600)
            _activeHint.value = null
            _hintCooldown.value = false
        }
    }

    fun moveBlock(blockId: Int, newX: Int, newY: Int) {
        if (_isWon.value || _isFailed.value || _isExiting.value || _isPaused.value) return

        val currentList = _blocks.value
        val blockIndex = currentList.indexOfFirst { it.id == blockId }
        if (blockIndex == -1) return

        val block = currentList[blockIndex]
        if (block.x == newX && block.y == newY) return

        if (_activeHint.value != null) {
            _activeHint.value = null
            _hintCooldown.value = false
            hintJob?.cancel()
        }

        if (_currentLevel.value == 1 && _showTutorial.value) {
            if (_gameMode.value == GameMode.CLASSIC) {
                if (_tutorialStep.value == 0 && blockId == 2 && newY >= 3) {
                    _tutorialStep.value = 1
                } else if (_tutorialStep.value == 1 && blockId == 1 && newX >= 4) {
                    completeTutorialIfActive()
                }
            } else {
                if (_tutorialStep.value == 1 && blockId == 101 && newX < 2) {
                    _tutorialStep.value = 2
                } else if (_tutorialStep.value == 2 && blockId == 102 && newY > 3) {
                    completeTutorialIfActive()
                }
            }
        }

        undoStack.add(currentList.map { it.copyBlock() })
        _canUndo.value = undoStack.size > 1

        val updatedList = currentList.map { it.copyBlock() }.toMutableList()
        val target = updatedList[blockIndex]
        target.x = newX
        target.y = newY

        _movesCount.value += 1
        _movesLeft.value -= 1
        pulsePuppyHappy(900L)

        if (_isGhostActive.value) {
            _isGhostActive.value = false
            _activePowerUp.value = null
        }

        if (_gameMode.value == GameMode.CLASSIC) {
            if (target.type == BlockType.TARGET && newX >= 4) {
                _blocks.value = updatedList
                triggerClassicWinSequence()
                return
            }
        } else {
            val gridSize = _levelData.value?.gridSize ?: 8
            var escaped = false

            if (target.type == BlockType.COLOR) {
                val blockW = if (target.dir == Direction.H) target.size else 1
                val blockH = if (target.dir == Direction.V) target.size else 1
                if (target.x < 0 || target.x > gridSize - blockW || target.y < 0 || target.y > gridSize - blockH) {
                    escaped = true
                }
            }

            if (escaped) {
                soundManager.playCrush()
                triggerShake()
                val pxNorm = when {
                    target.dir == Direction.H && target.x < 0 -> 0.02f
                    target.dir == Direction.H -> 0.98f
                    else -> (block.x + 0.5f) / gridSize.toFloat()
                }
                val pyNorm = when {
                    target.dir == Direction.V && target.y < 0 -> 0.02f
                    target.dir == Direction.V -> 0.98f
                    else -> (block.y + 0.5f) / gridSize.toFloat()
                }
                spawnParticles(pxNorm, pyNorm, target.color?.hex ?: 0xFF00FFFF, count = 24)

                _timerSeconds.value += 5
                _maxTimerSeconds.value = maxOf(_maxTimerSeconds.value, _timerSeconds.value)
                soundManager.playCoin()
                emitTimeBonus("+5s")

                updatedList.removeAt(blockIndex)
                _blocks.value = updatedList

                if (updatedList.none { it.type == BlockType.COLOR }) {
                    onLevelWin()
                    return
                }
            } else {
                _blocks.value = updatedList
            }
        }

        _blocks.value = updatedList

        if (_movesLeft.value <= 0 && !_isWon.value && !_isExiting.value) {
            onLevelFail()
        }
    }

    private fun triggerClassicWinSequence() {
        completeTutorialIfActive()
        _isExiting.value = true
        _puppyMood.value = PuppyMood.WON
        timerJob?.cancel()
        soundManager.playWin()
        spawnParticles(0.95f, 0.42f, 0xFFFFD400, count = 18)

        viewModelScope.launch {
            delay(880)
            onLevelWin()
        }
    }

    fun rotateBlock(blockId: Int) {
        if (_gameMode.value != GameMode.SCREW) return
        if (_isWon.value || _isFailed.value || _isPaused.value) return

        val currentList = _blocks.value
        val blockIndex = currentList.indexOfFirst { it.id == blockId }
        if (blockIndex == -1) return
        val block = currentList[blockIndex]

        if (_currentLevel.value == 1 && _showTutorial.value && _tutorialStep.value == 0 && blockId == 101) {
            _tutorialStep.value = 1
        }

        val gridSize = _levelData.value?.gridSize ?: 8
        val newDir = if (block.dir == Direction.H) Direction.V else Direction.H
        val newW = if (newDir == Direction.H) block.size else 1
        val newH = if (newDir == Direction.V) block.size else 1

        fun overlaps(b1: BlockData, b2: BlockData): Boolean {
            val w1 = if (b1.dir == Direction.H) b1.size else 1
            val h1 = if (b1.dir == Direction.V) b1.size else 1
            val w2 = if (b2.dir == Direction.H) b2.size else 1
            val h2 = if (b2.dir == Direction.V) b2.size else 1
            return !(b2.x + w2 <= b1.x || b2.x >= b1.x + w1 || b2.y + h2 <= b1.y || b2.y >= b1.y + h1)
        }

        val centerX = block.x + (if (block.dir == Direction.H) block.size else 1) / 2f
        val centerY = block.y + (if (block.dir == Direction.V) block.size else 1) / 2f

        val candidates = buildList {
            for (nx in 0..(gridSize - newW)) {
                for (ny in 0..(gridSize - newH)) {
                    val cx = nx + newW / 2f
                    val cy = ny + newH / 2f
                    val dist = (cx - centerX) * (cx - centerX) + (cy - centerY) * (cy - centerY)
                    add(Triple(nx, ny, dist))
                }
            }
        }.sortedBy { it.third }

        val validPos = candidates.firstOrNull { (nx, ny, _) ->
            val rotated = block.copy(dir = newDir, x = nx, y = ny)
            currentList.none { it.id != blockId && overlaps(rotated, it) }
        }

        if (validPos == null) {
            soundManager.playError()
            return
        }

        undoStack.add(currentList.map { it.copyBlock() })
        _canUndo.value = undoStack.size > 1

        val updatedList = currentList.map { b ->
            if (b.id == blockId) b.copy(dir = newDir, x = validPos.first, y = validPos.second)
            else b.copyBlock()
        }
        _blocks.value = updatedList
        soundManager.playSlide()

        _movesCount.value += 1
        _movesLeft.value -= 1

        if (_isGhostActive.value) {
            _isGhostActive.value = false
            _activePowerUp.value = null
        }

        if (_movesLeft.value <= 0 && !_isWon.value) {
            onLevelFail()
        }
    }

    private fun triggerShake() {
        _shakeCount.value += 1
    }

    private fun spawnParticles(normX: Float, normY: Float, colorHex: Long, count: Int = 20) {
        val batch = List(count) { i ->
            BoardParticle(
                id = System.nanoTime() + i,
                normX = normX,
                normY = normY,
                colorHex = colorHex,
                vx = (Random.nextFloat() - 0.5f) * 0.45f,
                vy = (Random.nextFloat() - 0.5f) * 0.45f
            )
        }
        _particles.value = _particles.value + batch
        viewModelScope.launch {
            delay(850)
            val ids = batch.map { it.id }.toSet()
            _particles.value = _particles.value.filterNot { it.id in ids }
        }
    }

    private fun emitTimeBonus(text: String) {
        val item = TimeBonusPopup(id = System.nanoTime(), text = text)
        _timeBonuses.value = _timeBonuses.value + item
        viewModelScope.launch {
            delay(950)
            _timeBonuses.value = _timeBonuses.value.filterNot { it.id == item.id }
        }
    }

    private fun onLevelWin() {
        completeTutorialIfActive()
        _isExiting.value = false
        _isWon.value = true
        _puppyMood.value = PuppyMood.WON
        timerJob?.cancel()
        soundManager.pauseBgm()

        val minMoves = _levelData.value?.minMoves ?: 4
        val actualMoves = _movesCount.value
        val stars = when {
            actualMoves <= minMoves -> 3
            actualMoves <= minMoves + 1 -> 2
            else -> 1
        }
        _earnedStars.value = stars

        val baseReward = 5
        _earnedCoins.value = baseReward

        val lvl = _currentLevel.value
        if (_gameMode.value == GameMode.CLASSIC) {
            preferences.setClassicStars(lvl, stars)
            preferences.unlockedClassicLevel = lvl + 1
        } else {
            preferences.setScrewStars(lvl, stars)
            preferences.unlockedScrewLevel = lvl + 1
        }
    }

    private fun onLevelFail() {
        _isFailed.value = true
        timerJob?.cancel()
        soundManager.pauseBgm()
        soundManager.playFail()

        val currentLives = _lives.value
        if (currentLives > 0) {
            val newLives = currentLives - 1
            preferences.lives = newLives
            _lives.value = newLives
            if (preferences.lastLifeTimestamp <= 0L) {
                preferences.lastLifeTimestamp = System.currentTimeMillis()
            }
        }
    }

    fun continueWithAd() {
        if (_isWatchingAd.value) return
        viewModelScope.launch {
            _isWatchingAd.value = true
            delay(1000)
            _isWatchingAd.value = false
            _isFailed.value = false
            val restoredLives = minOf(5, _lives.value + 1)
            _lives.value = restoredLives
            preferences.lives = restoredLives
            _movesLeft.value = maxOf(_movesLeft.value, 0) + 5
            _timerSeconds.value = maxOf(_timerSeconds.value, 30)
            _maxTimerSeconds.value = maxOf(_maxTimerSeconds.value, _timerSeconds.value)
            soundManager.playStar(2)
            soundManager.playBgm()
            if (_gameMode.value == GameMode.SCREW) startTimer()
        }
    }

    fun restartLevel(deductLife: Boolean = false) {
        soundManager.playButtonPress()
        _showRestartDialog.value = false
        if (deductLife && _lives.value > 0) {
            val newLives = _lives.value - 1
            preferences.lives = newLives
            _lives.value = newLives
            if (preferences.lastLifeTimestamp <= 0L) {
                preferences.lastLifeTimestamp = System.currentTimeMillis()
            }
        }
        if (_lives.value <= 0) {
            navigateTo(Screen.SHOP)
            return
        }
        startLevel(_gameMode.value, _currentLevel.value)
    }

    fun claimRewardAndNext(doubled: Boolean) {
        val totalReward = _earnedCoins.value * (if (doubled) 2 else 1)
        addCoins(totalReward)
        _isWon.value = false
        startLevel(_gameMode.value, _currentLevel.value + 1)
    }

    fun addCoins(amount: Int) {
        val updated = _coins.value + amount
        _coins.value = updated
        preferences.coins = updated
    }

    fun spendCoins(amount: Int): Boolean {
        if (_coins.value >= amount) {
            val updated = _coins.value - amount
            _coins.value = updated
            preferences.coins = updated
            soundManager.playCoin()
            return true
        }
        soundManager.playError()
        return false
    }

    fun togglePowerUp(type: PowerUpType) {
        if (_isWon.value || _isFailed.value || _isExiting.value || _isPaused.value) return
        val count = _powerups.value.countFor(type)
        if (count <= 0) {
            soundManager.playError()
            _refillPowerUp.value = type
            return
        }

        when (type) {
            PowerUpType.HAMMER -> {
                soundManager.playButtonPress()
                _activePowerUp.value = if (_activePowerUp.value == PowerUpType.HAMMER) null else PowerUpType.HAMMER
            }
            PowerUpType.GHOST -> {
                _isGhostActive.value = true
                _activePowerUp.value = PowerUpType.GHOST
                _powerups.value = _powerups.value.decrement(PowerUpType.GHOST)
                preferences.savePowerups(_powerups.value)
                soundManager.playWin()
            }
            PowerUpType.SHUFFLE -> useShuffle()
            PowerUpType.MOVE_BOOST -> useMoveBoost()
            PowerUpType.UNDO -> useUndo()
        }
    }

    fun dismissRefillModal() {
        if (_isWatchingAd.value) return
        soundManager.playButtonPress()
        _refillPowerUp.value = null
    }

    fun refillPowerUpWithAd() {
        val item = _refillPowerUp.value ?: return
        if (_isWatchingAd.value) return
        viewModelScope.launch {
            _isWatchingAd.value = true
            delay(2000)
            _isWatchingAd.value = false
            _powerups.value = _powerups.value.increment(item, 1)
            preferences.savePowerups(_powerups.value)
            _refillPowerUp.value = null
            soundManager.playStar(2)
        }
    }

    fun refillPowerUpWithCoins() {
        val item = _refillPowerUp.value ?: return
        if (_isWatchingAd.value) return
        if (spendCoins(item.refillCost)) {
            _powerups.value = _powerups.value.increment(item, 3)
            preferences.savePowerups(_powerups.value)
            _refillPowerUp.value = null
            soundManager.playCollect()
        }
    }

    fun onBlockTapped(block: BlockData) {
        if (_activePowerUp.value != PowerUpType.HAMMER) return
        if (block.type == BlockType.TARGET || _hammerSmashTarget.value != null) {
            soundManager.playError()
            return
        }

        val gridSize = _levelData.value?.gridSize ?: 6
        val normX = (block.x + (if (block.dir == Direction.H) block.size / 2f else 0.5f)) / gridSize.toFloat()
        val normY = (block.y + (if (block.dir == Direction.V) block.size / 2f else 0.5f)) / gridSize.toFloat()
        val colorHex = block.color?.hex ?: 0xFF1FC4F7L

        _smashingBlockId.value = block.id
        soundManager.playHammerFly()
        _hammerSmashTarget.value = HammerSmashTarget(
            blockId = block.id,
            targetNormX = normX,
            targetNormY = normY,
            colorHex = colorHex
        )
    }

    fun onHammerImpact() {
        val target = _hammerSmashTarget.value ?: return
        soundManager.playHammerSmash()
        triggerShake()
        spawnParticles(target.targetNormX, target.targetNormY, target.colorHex, count = 24)
        val updated = _blocks.value.filter { it.id != target.blockId }
        _blocks.value = updated
        _powerups.value = _powerups.value.decrement(PowerUpType.HAMMER)
        preferences.savePowerups(_powerups.value)

        if (_gameMode.value == GameMode.SCREW && updated.none { it.type == BlockType.COLOR }) {
            onLevelWin()
        }
    }

    fun onHammerComplete() {
        _hammerSmashTarget.value = null
        _smashingBlockId.value = null
        _activePowerUp.value = null
    }

    private fun useShuffle() {
        val current = _blocks.value.map { it.copyBlock() }
        val obstacles = current.filter { it.type != BlockType.TARGET }

        val gridSize = _levelData.value?.gridSize ?: 6
        val gates = _levelData.value?.gates ?: emptyList()

        if (_gameMode.value == GameMode.CLASSIC) {
            // Swap positions among blocks of identical orientation and size, matching App.tsx
            val groups = obstacles.groupBy { "${it.dir}-${it.size}" }
            groups.values.forEach { group ->
                if (group.size >= 2) {
                    val coords = group.map { it.x to it.y }.shuffled()
                    group.forEachIndexed { idx, b ->
                        b.x = coords[idx].first
                        b.y = coords[idx].second
                    }
                }
            }
        } else {
            obstacles.shuffled().forEach { b ->
                val c = LevelGenerator.getScrewConstraints(b, current, gridSize, gates, isScrambling = true)
                if (b.dir == Direction.H) {
                    val range = (c.minX..c.maxX).filter { it != b.x }
                    if (range.isNotEmpty()) b.x = range.random()
                } else {
                    val range = (c.minY..c.maxY).filter { it != b.y }
                    if (range.isNotEmpty()) b.y = range.random()
                }
            }
        }

        _blocks.value = current
        soundManager.playWin()
        _powerups.value = _powerups.value.decrement(PowerUpType.SHUFFLE)
        preferences.savePowerups(_powerups.value)
    }

    private fun useMoveBoost() {
        _movesLeft.value += 5
        _timerSeconds.value += 30
        _maxTimerSeconds.value = maxOf(_maxTimerSeconds.value, _timerSeconds.value)
        soundManager.playWin()
        emitTimeBonus("+5 Moves")
        _powerups.value = _powerups.value.decrement(PowerUpType.MOVE_BOOST)
        preferences.savePowerups(_powerups.value)
    }

    private fun useUndo() {
        if (undoStack.size > 1) {
            undoStack.removeAt(undoStack.lastIndex)
            _blocks.value = undoStack.last().map { it.copyBlock() }
            _canUndo.value = undoStack.size > 1
            _movesLeft.value += 1
            _movesCount.value = maxOf(0, _movesCount.value - 1)
            soundManager.playButtonPress()
            _powerups.value = _powerups.value.decrement(PowerUpType.UNDO)
            preferences.savePowerups(_powerups.value)
        } else {
            soundManager.playError()
        }
    }

    fun buyLifeWithCoins() {
        if (_lives.value < 5 && spendCoins(20)) {
            val newLives = _lives.value + 1
            _lives.value = newLives
            preferences.lives = newLives
            soundManager.playCollect()
        }
    }

    fun watchAdForLife() {
        if (_lives.value >= 5 || _isWatchingAd.value) return
        viewModelScope.launch {
            _isWatchingAd.value = true
            delay(1800)
            _isWatchingAd.value = false
            val newLives = minOf(5, _lives.value + 1)
            _lives.value = newLives
            preferences.lives = newLives
            soundManager.playWin()
        }
    }

    fun buyCoinPack(coinsAmount: Int) {
        addCoins(coinsAmount)
        soundManager.playWin()
    }

    fun buyBundle(bundle: ShopBundle) {
        addCoins(bundle.coins)
        var inv = _powerups.value
        if (bundle.allPowerupsCount > 0) {
            PowerUpType.entries.forEach { t -> inv = inv.increment(t, bundle.allPowerupsCount) }
        }
        bundle.specificPowerups.forEach { t ->
            inv = inv.increment(t, 1)
        }
        _powerups.value = inv
        preferences.savePowerups(inv)
        if (bundle.fullHearts) {
            _lives.value = 5
            preferences.lives = 5
        }
        if (bundle.noAds) {
            _hasAdsRemoved.value = true
            _showAdsPopup.value = false
            preferences.hasAdsRemoved = true
        }
        soundManager.playWin()
    }

    fun buyPowerupItem(type: PowerUpType) {
        if (spendCoins(type.cost)) {
            _powerups.value = _powerups.value.increment(type, 1)
            preferences.savePowerups(_powerups.value)
            soundManager.playCollect()
        }
    }

    fun buyRemoveAds() {
        _hasAdsRemoved.value = true
        _showAdsPopup.value = false
        preferences.hasAdsRemoved = true
        soundManager.playWin()
    }

    fun setQuitDialog(show: Boolean) {
        _showQuitDialog.value = show
    }

    fun setGameQuitDialog(show: Boolean) {
        _showGameQuitDialog.value = show
    }

    fun confirmQuitGameToMenu() {
        _showGameQuitDialog.value = false
        _isPaused.value = false
        timerJob?.cancel()
        if (_lives.value > 0 && !_isWon.value && !_isFailed.value && _movesCount.value > 0) {
            val newLives = _lives.value - 1
            preferences.lives = newLives
            _lives.value = newLives
            if (preferences.lastLifeTimestamp <= 0L) {
                preferences.lastLifeTimestamp = System.currentTimeMillis()
            }
        }
        navigateTo(Screen.MENU)
    }

    fun setRestartDialog(show: Boolean) {
        _showRestartDialog.value = show
    }

    fun setPolicyDialog(show: Boolean) {
        _showPolicyDialog.value = show
    }

    fun setTermsDialog(show: Boolean) {
        _showTermsDialog.value = show
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundManager.isSfxEnabled = enabled
        preferences.isSoundEnabled = enabled
        _isSoundEnabled.value = enabled
    }

    fun setMusicEnabled(enabled: Boolean) {
        soundManager.isMusicEnabled = enabled
        preferences.isMusicEnabled = enabled
        _isMusicEnabled.value = enabled
        if (enabled) soundManager.playBgm() else soundManager.pauseBgm()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        soundManager.isHapticsEnabled = enabled
        preferences.isHapticsEnabled = enabled
        _isHapticsEnabled.value = enabled
    }

    fun setMasterVolume(vol: Float) {
        preferences.masterVolume = vol
        _masterVolume.value = vol
        soundManager.sfxVolume = vol
        soundManager.updateMusicVolume(vol * 0.8f)
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
        timerJob?.cancel()
        lifeTickerJob?.cancel()
        puppyMoodJob?.cancel()
        hintJob?.cancel()
        adsPopupJob?.cancel()
    }
}
