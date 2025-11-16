package com.user.taskquest.ui.animations

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Common animation constants and utilities for the app.
 */
object Animations {
    // Duration constants
    const val DURATION_SHORT = 150
    const val DURATION_MEDIUM = 300
    const val DURATION_LONG = 500

    // Easing functions
    val EASE_IN_OUT = FastOutSlowInEasing
    val EASE_OUT = EaseOut
    val EASE_IN = EaseIn

    /**
     * Spring animation spec for bouncy effects
     */
    fun <T> bounceSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /**
     * Tween animation spec for smooth transitions
     */
    fun <T> smoothTween(durationMillis: Int = DURATION_MEDIUM) = tween<T>(
        durationMillis = durationMillis,
        easing = EASE_IN_OUT
    )
}

/**
 * Animates scale and alpha for a "pop" effect when items appear.
 */
@Composable
fun Modifier.scaleInAnimation(visible: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = Animations.bounceSpring(),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = Animations.smoothTween(),
        label = "alpha"
    )

    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * Slide in from the bottom animation
 */
@Composable
fun Modifier.slideInFromBottom(visible: Boolean, delay: Int = 0): Modifier {
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 100f,
        animationSpec = Animations.smoothTween(
            durationMillis = Animations.DURATION_MEDIUM + delay
        ),
        label = "offsetY"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = Animations.smoothTween(
            durationMillis = Animations.DURATION_MEDIUM + delay
        ),
        label = "alpha"
    )

    return this.graphicsLayer {
        translationY = offsetY
        this.alpha = alpha
    }
}

/**
 * Pulse animation for emphasis (e.g., on level up)
 */
@Composable
fun Modifier.pulseAnimation(trigger: Boolean): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    return if (trigger) {
        this.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    } else {
        this
    }
}

/**
 * Shake animation for errors or invalid actions
 */
@Composable
fun Modifier.shakeAnimation(trigger: Boolean): Modifier {
    var currentTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(trigger) {
        if (trigger && !currentTrigger) {
            currentTrigger = true
        }
    }

    val offsetX by animateFloatAsState(
        targetValue = if (currentTrigger) 0f else 0f,
        animationSpec = repeatable(
            iterations = 3,
            animation = tween(50),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake",
        finishedListener = { currentTrigger = false }
    )

    return this.graphicsLayer {
        translationX = if (currentTrigger) {
            when ((offsetX * 3).toInt() % 2) {
                0 -> -10f
                else -> 10f
            }
        } else 0f
    }
}

/**
 * Animated visibility for list items
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedListItem(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = Animations.smoothTween()) +
                expandVertically(animationSpec = Animations.smoothTween()),
        exit = fadeOut(animationSpec = Animations.smoothTween()) +
                shrinkVertically(animationSpec = Animations.smoothTween())
    ) {
        content()
    }
}

/**
 * Cross-fade animation for content transitions
 */
@Composable
fun AnimatedCrossfade(
    targetState: Any,
    content: @Composable (Any) -> Unit
) {
    Crossfade(
        targetState = targetState,
        animationSpec = Animations.smoothTween(),
        label = "crossfade"
    ) { state ->
        content(state)
    }
}

/**
 * Progress bar animation
 */
@Composable
fun animateProgressAsState(
    targetValue: Float,
    label: String = "progress"
): State<Float> {
    return animateFloatAsState(
        targetValue = targetValue,
        animationSpec = Animations.smoothTween(Animations.DURATION_LONG),
        label = label
    )
}
