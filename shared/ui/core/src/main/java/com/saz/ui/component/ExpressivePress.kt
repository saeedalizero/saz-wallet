package com.saz.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.launch

private const val PressedScale = 0.94f
private const val BounceDamping = 0.45f
private const val BounceStiffness = 600f
private const val PressedAlpha = 0.10f

/** Springy squash-and-release for components that draw their own ripple (buttons, cards, chips). */
fun Modifier.expressivePress(): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) PressedScale else 1f,
        animationSpec = spring(BounceDamping, BounceStiffness),
        label = "press",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.pointerInput(Unit) {
        // Observes only: nothing is consumed, so clicks and scrolling behave as before.
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            pressed = true
            waitForUpOrCancellation(pass = PointerEventPass.Initial)
            pressed = false
        }
    }
}

/** App-wide indication, so every plain `clickable` row, chip and tile bounces too. */
object BounceIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        BounceNode(interactionSource)

    override fun equals(other: Any?): Boolean = other === this

    override fun hashCode(): Int = System.identityHashCode(this)
}

private class BounceNode(
    private val interactionSource: InteractionSource,
) : Modifier.Node(), DrawModifierNode {
    private val scale = Animatable(1f)
    private val overlay = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> animate(PressedScale, PressedAlpha)
                    is PressInteraction.Release, is PressInteraction.Cancel -> animate(1f, 0f)
                    is FocusInteraction.Focus -> animate(1f, PressedAlpha)
                    is FocusInteraction.Unfocus -> animate(1f, 0f)
                }
            }
        }
    }

    private fun animate(toScale: Float, toAlpha: Float) {
        coroutineScope.launch { scale.animateTo(toScale, spring(BounceDamping, BounceStiffness)) }
        coroutineScope.launch { overlay.animateTo(toAlpha) }
    }

    override fun ContentDrawScope.draw() {
        scale(scale.value) {
            this@draw.drawContent()
        }
        if (overlay.value > 0f) drawRect(Color.Gray.copy(alpha = overlay.value))
    }
}
