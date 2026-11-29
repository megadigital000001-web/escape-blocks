package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager(private val context: Context) {

    private var soundPool: SoundPool? = null
    private var bgmPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    private var soundIdCoin: Int = 0
    private var soundIdStar: Int = 0
    private var soundIdCrush: Int = 0
    private var soundIdFail: Int = 0
    private var soundIdClear: Int = 0
    private var soundIdButtonPress: Int = 0

    var sfxVolume: Float = 1.0f
    var musicVolume: Float = 0.8f
    var isSfxEnabled: Boolean = true
    var isMusicEnabled: Boolean = true
    var isHapticsEnabled: Boolean = true

    private val cellStepNotes = doubleArrayOf(1318.51, 1396.91, 1567.98, 1760.00, 1567.98)
    private val appearNotes = doubleArrayOf(1046.50, 1174.66, 1318.51, 1396.91, 1567.98, 1760.00)

    private val cachedTones = mutableMapOf<String, ShortArray>()

    init {
        initSoundPool()
        initVibrator()
    }

    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build().apply {
                soundIdCoin = load(context, R.raw.sfx_coin, 1)
                soundIdStar = load(context, R.raw.sfx_star, 1)
                soundIdCrush = load(context, R.raw.sfx_crush, 1)
                soundIdFail = load(context, R.raw.sfx_fail, 1)
                soundIdClear = load(context, R.raw.sfx_clear, 1)
                soundIdButtonPress = load(context, R.raw.sfx_button_press, 1)
            }
    }

    private fun initVibrator() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playBgm() {
        if (!isMusicEnabled) return
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(context, R.raw.sfx_bgm)?.apply {
                    isLooping = true
                    setVolume(musicVolume, musicVolume)
                }
            }
            if (bgmPlayer?.isPlaying == false) {
                bgmPlayer?.start()
            }
        } catch (_: Exception) {}
    }

    fun pauseBgm() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (_: Exception) {}
    }

    fun stopBgm() {
        try {
            bgmPlayer?.stop()
            bgmPlayer?.release()
            bgmPlayer = null
        } catch (_: Exception) {}
    }

    fun updateMusicVolume(volume: Float) {
        musicVolume = volume
        try {
            bgmPlayer?.setVolume(volume, volume)
        } catch (_: Exception) {}
    }

    private fun playSfx(soundId: Int, rate: Float = 1.0f) {
        if (!isSfxEnabled || soundId == 0) return
        soundPool?.play(soundId, sfxVolume, sfxVolume, 1, 0, rate)
    }

    fun playButtonPress() {
        playSfx(soundIdButtonPress, 1.0f)
        vibrate(14)
    }

    fun playTap() {
        playButtonPress()
    }

    fun playCellStep(stepIndex: Int = 0) {
        if (!isSfxEnabled) return
        val noteIdx = kotlin.math.abs(stepIndex) % cellStepNotes.size
        val freq = cellStepNotes[noteIdx]
        val samples = cachedTones.getOrPut("step_$noteIdx") {
            synthesizeMarimbaTone(freq, durationSec = 0.14, gain = 0.28)
        }
        playPcmSamples(samples)
        vibrate(10)
    }

    fun playTileAppear(index: Int = 0) {
        if (!isSfxEnabled) return
        val noteIdx = kotlin.math.abs(index) % appearNotes.size
        val freq = appearNotes[noteIdx]
        val samples = cachedTones.getOrPut("appear_$noteIdx") {
            synthesizeMarimbaTone(freq, durationSec = 0.11, gain = 0.18)
        }
        playPcmSamples(samples)
    }

    fun playSlide() {
        playCellStep(0)
        vibrate(16)
    }

    fun playError() {
        val samples = cachedTones.getOrPut("error_thud") {
            synthesizeSweepTone(150.0, 50.0, durationSec = 0.10, gain = 0.24)
        }
        playPcmSamples(samples)
        vibrate(55)
    }

    fun playCoin() {
        playSfx(soundIdCoin, 1.0f)
        vibrate(20)
    }

    fun playCollect() {
        val samples = cachedTones.getOrPut("collect_chime") {
            synthesizeSweepTone(800.0, 1600.0, durationSec = 0.14, gain = 0.22)
        }
        playPcmSamples(samples)
        vibrate(25)
    }

    fun playStar(index: Int = 0) {
        val pitch = 1.0f + (index * 0.14f)
        playSfx(soundIdStar, pitch.coerceIn(0.5f, 2.0f))
        vibrate(32)
    }

    fun playHammerFly() {
        if (!isSfxEnabled) return
        val samples = cachedTones.getOrPut("hammer_fly") {
            synthesizeSweepTone(320.0, 880.0, durationSec = 0.26, gain = 0.24)
        }
        playPcmSamples(samples)
    }

    fun playHammerSmash() {
        playSfx(soundIdCrush, 1.05f)
        vibrate(85)
    }

    fun playCrush() {
        playSfx(soundIdCrush, 1.0f)
        vibrate(80)
    }

    fun playWin() {
        playClear()
    }

    fun playSuccessSwell() {
        if (!isSfxEnabled) return
        val samples = cachedTones.getOrPut("success_swell") {
            synthesizeSweepTone(220.0, 820.0, durationSec = 0.45, gain = 0.22)
        }
        playPcmSamples(samples)
    }

    fun playClear() {
        playSfx(soundIdClear, 1.0f)
        vibratePattern(longArrayOf(0, 50, 80, 100))
    }

    fun playFail() {
        playSfx(soundIdFail, 1.0f)
        vibrate(120)
    }

    private fun synthesizeMarimbaTone(freq: Double, durationSec: Double, gain: Double): ShortArray {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 28.0) * (1.0 - exp(-t * 600.0))
            val mallet = exp(-t * 140.0) * 0.28 * sin(2.0 * PI * (freq * 2.0) * t)
            val body = exp(-t * 80.0) * 0.18 * sin(2.0 * PI * (freq * 0.5) * t)
            val wave = sin(2.0 * PI * freq * t) * env + mallet + body
            out[i] = (wave * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeSweepTone(startFreq: Double, endFreq: Double, durationSec: Double, gain: Double): ShortArray {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - frac) * (1.0 - exp(-i / 60.0))
            val wave = sin(phase) * env
            out[i] = (wave * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcmSamples(samples: ShortArray) {
        if (!isSfxEnabled) return
        val vol = sfxVolume
        thread(isDaemon = true) {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val byteLen = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(byteLen, 1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.setVolume(vol)
                track.play()
                Thread.sleep((samples.size * 1000L / sampleRate) + 30L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {}
            }
        }
    }

    fun vibrate(durationMs: Long) {
        if (!isHapticsEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    private fun vibratePattern(pattern: LongArray) {
        if (!isHapticsEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, -1)
            }
        } catch (_: Exception) {}
    }

    fun release() {
        stopBgm()
        soundPool?.release()
        soundPool = null
    }
}
