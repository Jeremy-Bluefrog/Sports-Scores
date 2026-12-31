package com.example.util

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Distinct Material 3 Expressive tactile cues for live score changes.
 * Higher ordinal = higher priority when coalescing multiple updates from one poll cycle.
 */
enum class ScoreHapticCue {
    TICK,
    GOAL,
    LEAD_CHANGE
}

/**
 * Provides the user's persisted haptics toggle (`AlertSettings.hapticsEnabled`) to UI
 * components that trigger tactile score feedback.
 */
val LocalLiveHapticsEnabled = staticCompositionLocalOf { true }

/**
 * Hardware-friendly Material 3 Expressive haptic engine built on Android 12+ (`minSdk = 31`)
 * [VibrationEffect.Composition] primitives with safe waveform and Compose [HapticFeedback]
 * fallbacks for devices or emulators without primitive support.
 */
object LiveScoreHaptics {

    private const val MIN_CUE_INTERVAL_MS = 450L

    @Volatile
    private var lastPlayedMillis: Long = 0L

    fun play(
        context: Context,
        cue: ScoreHapticCue,
        fallbackHaptics: HapticFeedback? = null,
        bypassDebounce: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        if (!bypassDebounce && now - lastPlayedMillis < MIN_CUE_INTERVAL_MS) return
        lastPlayedMillis = now

        val playedNative = runCatching {
            val vibrator = resolveVibrator(context) ?: return@runCatching false
            if (!vibrator.hasVibrator()) return@runCatching false

            val effect = buildEffect(vibrator, cue)
            vibrator.vibrate(effect)
            true
        }.getOrDefault(false)

        if (!playedNative && fallbackHaptics != null) {
            runCatching {
                val type = when (cue) {
                    ScoreHapticCue.TICK -> HapticFeedbackType.TextHandleMove
                    ScoreHapticCue.GOAL, ScoreHapticCue.LEAD_CHANGE -> HapticFeedbackType.LongPress
                }
                fallbackHaptics.performHapticFeedback(type)
            }
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? =
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator

    private fun buildEffect(vibrator: Vibrator, cue: ScoreHapticCue): VibrationEffect {
        val canCompose = vibrator.areAllPrimitivesSupported(
            VibrationEffect.Composition.PRIMITIVE_CLICK,
            VibrationEffect.Composition.PRIMITIVE_TICK
        )

        if (canCompose) {
            val hasRise = vibrator.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                VibrationEffect.Composition.PRIMITIVE_THUD
            )
            val composition = VibrationEffect.startComposition()
            when (cue) {
                ScoreHapticCue.TICK -> {
                    composition.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.52f)
                }
                ScoreHapticCue.GOAL -> {
                    if (hasRise) {
                        composition
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.72f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.92f, 55)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f, 45)
                    } else {
                        composition
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.7f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f, 60)
                    }
                }
                ScoreHapticCue.LEAD_CHANGE -> {
                    if (hasRise) {
                        composition
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.82f, 45)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 50)
                    } else {
                        composition
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.8f, 45)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 55)
                    }
                }
            }
            return composition.compose()
        }

        // Smooth waveform fallback using amplitude modulation
        return when (cue) {
            ScoreHapticCue.TICK -> VibrationEffect.createOneShot(18L, 110)
            ScoreHapticCue.GOAL -> VibrationEffect.createWaveform(
                longArrayOf(0L, 26L, 55L, 48L),
                intArrayOf(0, 150, 0, 235),
                -1
            )
            ScoreHapticCue.LEAD_CHANGE -> VibrationEffect.createWaveform(
                longArrayOf(0L, 20L, 40L, 30L, 45L, 52L),
                intArrayOf(0, 140, 0, 185, 0, 245),
                -1
            )
        }
    }
}
