package ch.olivsoft.android.blindman

import android.content.Context
import android.media.SoundPool
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation

enum class Effect(
    private val hapticFeedback: Int = -1,
    private val rawSoundID: Int = -1,
    private val hasAnimation: Boolean = false,
    private val hasListener: Boolean = false
) {
    GRAB(HapticFeedbackConstants.LONG_PRESS),
    HIT(HapticFeedbackConstants.VIRTUAL_KEY, R.raw.boing),
    OVER(HapticFeedbackConstants.VIRTUAL_KEY, R.raw.crash, true),
    GOAL(-1, R.raw.tada, true, true);

    private var soundID = -1
    private var alphaAnimation: Animation? = null

    companion object {
        private val soundPool = SoundPool.Builder().setMaxStreams(3).build()

        fun loadDynamicElements(context: Context?, listener: Animation.AnimationListener?) {
            // Load sounds and animations according to flags
            entries.filter { it.rawSoundID >= 0 }.forEach {
                it.soundID = soundPool.load(context, it.rawSoundID, 1)
            }
            // A null listener means we use Compose animations
            if (listener == null)
                return
            // Alpha animation with 3 dim-down-then-brighten-up phases
            entries.filter { it.hasAnimation }.forEach {
                it.alphaAnimation = AlphaAnimation(1.0f, 0.7f).apply {
                    duration = 50
                    repeatMode = Animation.REVERSE
                    repeatCount = 5
                    if (it.hasListener)
                        setAnimationListener(listener)
                }
            }
        }
    }

    fun makeEffect(view: View) {
        // These calls all return immediately, the effects are done
        // in parallel asynchronously. Therefore, the order does not matter.
        // We use "alphaAnimation" because View also has an "animation" property.
        with(view) {
            if (hasAnimation && alphaAnimation != null)
                startAnimation(alphaAnimation)
            if (isHapticFeedbackEnabled && hapticFeedback >= 0)
                performHapticFeedback(hapticFeedback)
            makeSoundEffect(isSoundEffectsEnabled)
        }
    }

    fun makeSoundEffect(isSoundEffectsEnabled: Boolean) {
        if (isSoundEffectsEnabled && soundID >= 0)
            soundPool.play(
                soundID, 1.0f, 1.0f, 0, 0, 1.0f
            )
    }
}
