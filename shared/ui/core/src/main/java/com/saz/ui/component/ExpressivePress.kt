package com.saz.ui.component

import android.animation.ValueAnimator
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.launch

private const val PressedScale = 0.97f
private const val BounceDamping = 0.72f
private const val BounceStiffness = 700f
private const val PressedAlpha = 0.08f

/**
 * Press feedback is supplied by [BounceIndication] at the app theme level.
 * Keep this helper as a no-op so call sites can opt into the shared convention without
 * allocating a composed modifier for every item in a lazy list.
 */
fun Modifier.expressivePress(): Modifier = this

/** App-wide indication, so every plain clickable row, chip and tile bounces too. */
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
        // Respect Android's system animator scale. When motion is disabled, retain a static
        // pressed/focus state instead of forcing movement on users who reduced animation.
        val motionEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            ValueAnimator.areAnimatorsEnabled()

        coroutineScope.launch {
            if (motionEnabled) {
                scale.animateTo(toScale, spring(BounceDamping, BounceStiffness))
            } else {
                scale.snapTo(1f)
            }
        }
        coroutineScope.launch {
            if (motionEnabled) {
                overlay.animateTo(toAlpha)
            } else {
                overlay.snapTo(toAlpha)
            }
        }
    }

    override fun ContentDrawScope.draw() {
        scale(scale.value) {
            this@draw.drawContent()
        }
        if (overlay.value > 0f) drawRect(Color.Gray.copy(alpha = overlay.value))
    }
}
