/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.creditcard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.motion.millisOf
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border

private const val WIDTH_STEPS: Float = 80f
private const val ASPECT_RATIO: Float = 1.586f
private const val PADDING_STEPS: Float = 5f
private const val CHIP_WIDTH_STEPS: Float = 10f
private const val CHIP_HEIGHT_STEPS: Float = 7.5f
private const val STRIPE_STEPS: Float = 10f
private const val SIGNATURE_STEPS: Float = 9f
private const val PERSPECTIVE: Float = 12f

/**
 * The picture of a payment card with two sides: the front with a chip, the name of the network, the number, the holder
 * and the expiry, and the back with the stripe, the signature area and the security code.
 *
 * It only shows the texts it is given and takes no input: hand it a number that is already masked, such as
 * "**** **** **** 4242", and never keep or show a full number or a real security code longer than needed. The whole
 * card is one toggle with the role of a button, named as a payment card, that says which side shows; a click, Enter
 * or Space turns it. The turn becomes a cross-fade when the motion is reduced.
 *
 * @param number the number on the front, masked by the caller.
 * @param holder the name of the holder on the front.
 * @param expiry the expiry on the front, written by the caller, such as "08/29".
 * @param securityCode the security code on the back, masked by the caller where it must not show.
 * @param modifier the modifier of the card.
 * @param state which side shows.
 * @param style the look, the texts and the motion of the card.
 * @param network the name or the mark of the network in the top end corner of the front.
 * @since 1.0.0
 */
@Composable
public fun CreditCard(
    number: String,
    holder: String,
    expiry: String,
    securityCode: String,
    modifier: Modifier = Modifier,
    state: CreditCardState = rememberCreditCardState(),
    style: CreditCardStyle = creditCardStyle(),
    network: @Composable () -> Unit = {},
) {
    val source = remember { MutableInteractionSource() }
    val isTurning = style.isFlipAnimated
    val progress = animateFloatAsState(
        targetValue = 1f.takeIf { state.isFlipped } ?: 0f,
        animationSpec = style.flip.takeIf { isTurning } ?: style.fade,
        label = "credit card",
    )
    val isFrontShown by remember(isTurning) { derivedStateOf { turnOf(progress, isTurning).isShown(isBack = false) } }
    val isBackShown by remember(isTurning) { derivedStateOf { turnOf(progress, isTurning).isShown(isBack = true) } }
    val spoken = Modifier.semantics {
        contentDescription = style.label
        stateDescription = style.backLabel.takeIf { state.isFlipped } ?: style.frontLabel
    }
    val toggle = Modifier
        .focusOutline(source = source, shape = style.shape)
        .pressableCursor()
        .focusAnchor()
        .toggleable(
            value = state.isFlipped,
            interactionSource = source,
            indication = null,
            role = Role.Button,
            onValueChange = { isFlipped -> state.isFlipped = isFlipped },
        )
    Box(
        modifier = modifier.then(
            Modifier
                .width(style.width.scaledWithText())
                .aspectRatio(style.aspectRatio)
                .then(spoken)
                .then(toggle),
        ),
    ) {
        if (isFrontShown) {
            Side(progress = progress, isBack = false, style = style) {
                CardFront(number = number, holder = holder, expiry = expiry, style = style, network = network)
            }
        }
        if (isBackShown) {
            Side(progress = progress, isBack = true, style = style) {
                CardBack(securityCode = securityCode, style = style)
            }
        }
    }
}

@Composable
private fun BoxScope.Side(
    progress: State<Float>,
    isBack: Boolean,
    style: CreditCardStyle,
    content: @Composable () -> Unit,
) {
    val turned = Modifier.graphicsLayer {
        val turn = turnOf(progress = progress, isTurning = style.isFlipAnimated)
        alpha = turn.alphaOf(isBack)
        rotationY = turn.rotationOf(isBack)
        cameraDistance = style.perspective * density
    }
    Box(
        modifier = Modifier
            .matchParentSize()
            .then(turned)
            .surface(shape = style.shape, color = style.container, border = style.border),
    ) { content() }
}

private fun turnOf(progress: State<Float>, isTurning: Boolean): CardTurn =
    CardTurn(progress = progress.value, isTurning = isTurning)

internal fun defaultCreditCardStyle(theme: Theme): CreditCardStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = ComponentTexts.creditCard
    val motion = theme.motion
    val mono = theme.typography.families.mono
    return CreditCardStyle(
        width = theme.spacing(WIDTH_STEPS),
        aspectRatio = ASPECT_RATIO,
        shape = theme.radii.shape(theme.radii.xl2),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(PADDING_STEPS),
        contentColor = colors.content.strong,
        numberStyle = theme.textStyleOf(size = scale.lg, weight = FontWeight.Medium, family = mono),
        valueStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        labelStyle = theme.textStyleOf(size = scale.xs),
        labelColor = colors.content.subtle,
        labelGap = theme.spacing(1f),
        chipWidth = theme.spacing(CHIP_WIDTH_STEPS),
        chipHeight = theme.spacing(CHIP_HEIGHT_STEPS),
        chipShape = theme.radii.shape(theme.radii.sm),
        chipColor = colors.fill.soft,
        chipBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        stripeColor = colors.content.strong,
        stripeHeight = theme.spacing(STRIPE_STEPS),
        stripeOffset = theme.spacing(PADDING_STEPS),
        signatureColor = colors.fill.soft,
        signatureHeight = theme.spacing(SIGNATURE_STEPS),
        signatureShape = theme.radii.shape(theme.radii.sm),
        codeStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium, family = mono),
        codeColor = colors.content.strong,
        label = texts.label.text(theme.formats),
        frontLabel = texts.front.text(theme.formats),
        backLabel = texts.back.text(theme.formats),
        holderLabel = texts.holder.text(theme.formats),
        expiryLabel = texts.expiry.text(theme.formats),
        securityCodeLabel = texts.securityCode.text(theme.formats),
        flip = tween(durationMillis = millisOf(motion.durations.long), easing = motion.easings.emphasized),
        fade = tween(durationMillis = millisOf(motion.durations.short), easing = motion.easings.standard),
        isFlipAnimated = !motion.isReduced,
        perspective = PERSPECTIVE,
    )
}
