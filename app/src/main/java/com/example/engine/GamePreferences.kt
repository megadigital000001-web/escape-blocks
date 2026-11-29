package com.example.engine

import android.content.Context
import android.content.SharedPreferences
import com.example.model.PowerUpInventory
import com.example.model.PowerUpType
import org.json.JSONObject

class GamePreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("escape_block_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_COINS = "coins"
        private const val KEY_LIVES = "lives"
        private const val KEY_LAST_LIFE_TIME = "last_life_time"
        private const val KEY_UNLOCKED_CLASSIC = "unlocked_classic"
        private const val KEY_UNLOCKED_SCREW = "unlocked_screw"
        private const val KEY_CLASSIC_STARS = "classic_stars"
        private const val KEY_SCREW_STARS = "screw_stars"
        private const val KEY_POWERUPS = "powerups"
        private const val KEY_ADS_REMOVED = "ads_removed"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_VOLUME = "master_volume"
        private const val KEY_TUTORIAL_CLASSIC = "tutorial_classic_done"
        private const val KEY_TUTORIAL_SCREW = "tutorial_screw_done"
        const val REGEN_TIME_MS: Long = 20 * 60 * 1000L
    }

    var coins: Int
        get() = prefs.getInt(KEY_COINS, 250)
        set(value) = prefs.edit().putInt(KEY_COINS, value).apply()

    var lives: Int
        get() = prefs.getInt(KEY_LIVES, 5)
        set(value) = prefs.edit().putInt(KEY_LIVES, value.coerceIn(0, 5)).apply()

    var lastLifeTimestamp: Long
        get() = prefs.getLong(KEY_LAST_LIFE_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_LIFE_TIME, value).apply()

    var unlockedClassicLevel: Int
        get() = prefs.getInt(KEY_UNLOCKED_CLASSIC, 1)
        set(value) = prefs.edit().putInt(KEY_UNLOCKED_CLASSIC, maxOf(unlockedClassicLevel, value)).apply()

    var unlockedScrewLevel: Int
        get() = prefs.getInt(KEY_UNLOCKED_SCREW, 1)
        set(value) = prefs.edit().putInt(KEY_UNLOCKED_SCREW, maxOf(unlockedScrewLevel, value)).apply()

    var hasAdsRemoved: Boolean
        get() = prefs.getBoolean(KEY_ADS_REMOVED, false)
        set(value) = prefs.edit().putBoolean(KEY_ADS_REMOVED, value).apply()

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()

    var isMusicEnabled: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MUSIC_ENABLED, value).apply()

    var isHapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, value).apply()

    var masterVolume: Float
        get() = prefs.getFloat(KEY_VOLUME, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_VOLUME, value).apply()

    var hasCompletedClassicTutorial: Boolean
        get() = prefs.getBoolean(KEY_TUTORIAL_CLASSIC, false)
        set(value) = prefs.edit().putBoolean(KEY_TUTORIAL_CLASSIC, value).apply()

    var hasCompletedScrewTutorial: Boolean
        get() = prefs.getBoolean(KEY_TUTORIAL_SCREW, false)
        set(value) = prefs.edit().putBoolean(KEY_TUTORIAL_SCREW, value).apply()

    fun getClassicStars(level: Int): Int {
        val jsonStr = prefs.getString(KEY_CLASSIC_STARS, "{}") ?: "{}"
        return try {
            JSONObject(jsonStr).optInt(level.toString(), 0)
        } catch (_: Exception) {
            0
        }
    }

    fun setClassicStars(level: Int, stars: Int) {
        val jsonStr = prefs.getString(KEY_CLASSIC_STARS, "{}") ?: "{}"
        try {
            val json = JSONObject(jsonStr)
            val current = json.optInt(level.toString(), 0)
            json.put(level.toString(), maxOf(current, stars))
            prefs.edit().putString(KEY_CLASSIC_STARS, json.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getScrewStars(level: Int): Int {
        val jsonStr = prefs.getString(KEY_SCREW_STARS, "{}") ?: "{}"
        return try {
            JSONObject(jsonStr).optInt(level.toString(), 0)
        } catch (_: Exception) {
            0
        }
    }

    fun setScrewStars(level: Int, stars: Int) {
        val jsonStr = prefs.getString(KEY_SCREW_STARS, "{}") ?: "{}"
        try {
            val json = JSONObject(jsonStr)
            val current = json.optInt(level.toString(), 0)
            json.put(level.toString(), maxOf(current, stars))
            prefs.edit().putString(KEY_SCREW_STARS, json.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getPowerups(): PowerUpInventory {
        val jsonStr = prefs.getString(KEY_POWERUPS, null)
        if (jsonStr != null) {
            try {
                val json = JSONObject(jsonStr)
                return PowerUpInventory(
                    hammer = json.optInt("hammer", 3),
                    moveBoost = json.optInt("moveBoost", 3),
                    shuffle = json.optInt("shuffle", 3),
                    ghost = json.optInt("ghost", 3),
                    undo = json.optInt("undo", 3)
                )
            } catch (_: Exception) {}
        }
        return PowerUpInventory()
    }

    fun savePowerups(inventory: PowerUpInventory) {
        try {
            val json = JSONObject().apply {
                put("hammer", inventory.hammer)
                put("moveBoost", inventory.moveBoost)
                put("shuffle", inventory.shuffle)
                put("ghost", inventory.ghost)
                put("undo", inventory.undo)
            }
            prefs.edit().putString(KEY_POWERUPS, json.toString()).apply()
        } catch (_: Exception) {}
    }

    fun checkLifeRegeneration(): Int {
        val currentLives = lives
        if (currentLives >= 5) {
            lastLifeTimestamp = 0L
            return 0
        }

        val now = System.currentTimeMillis()
        var start = lastLifeTimestamp
        if (start <= 0L) {
            start = now
            lastLifeTimestamp = start
        }

        val elapsed = now - start
        if (elapsed >= REGEN_TIME_MS) {
            val gainedLives = (elapsed / REGEN_TIME_MS).toInt()
            val newLives = minOf(5, currentLives + gainedLives)
            lives = newLives

            if (newLives < 5) {
                val remainder = elapsed % REGEN_TIME_MS
                lastLifeTimestamp = now - remainder
                return (((REGEN_TIME_MS - remainder) / 1000).toInt()).coerceAtLeast(0)
            } else {
                lastLifeTimestamp = 0L
                return 0
            }
        } else {
            return (((REGEN_TIME_MS - elapsed) / 1000).toInt()).coerceAtLeast(0)
        }
    }
}
