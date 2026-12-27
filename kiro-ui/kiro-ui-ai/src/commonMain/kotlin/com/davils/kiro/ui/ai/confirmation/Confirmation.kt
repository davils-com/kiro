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

package com.davils.kiro.ui.ai.confirmation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.disclosure.StateMark
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.ShieldCheck

/**
 * Asks a person to approve a request of an assistant, such as a tool call that changes data, with a button to reject
 * and one to approve; once decided, it shows the decision in place of the buttons.
 *
 * The decision is said to a screen reader when it appears. Nothing is run: [onDecide] hands the decision to the
 * caller, who sets [decision].
 *
 * A press decides only the request it began on, and a request is decided at most once. A request that just appeared,
 * also in the place of another one, takes no decision for the time in which the platform counts two presses as a
 * double click, so that the second click of the last decision does not decide it unread.
 *
 * @param request what the assistant asks to do.
 * @param decision what was decided, or `null` while the request waits.
 * @param onDecide called with the decision when a button is pressed.
 * @param modifier the modifier of the card, which fills the width of its parent.
 * @param style the look and the texts of the confirmation.
 * @param requestId what tells this request from the one before it, by default its text; give each request an
 * identifier of its own when two requests with the same text can follow each other in one place.
 * @param details more about the request below its text, such as the input of the call as code, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun Confirmation(
    request: String,
    decision: Decision?,
    onDecide: (Decision) -> Unit,
    modifier: Modifier = Modifier,
    style: ConfirmationStyle = confirmationStyle(),
    requestId: Any = request,
    details: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(style.padding),
        ),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(style.gap), verticalAlignment = Alignment.CenterVertically) {
            StateMark(icon = style.icon, color = style.iconColor, size = style.iconSize, spin = null)
            Text(text = style.title, modifier = Modifier.semantics { heading() }, style = style.titleStyle)
        }
        Text(text = request, style = style.requestStyle, color = style.requestColor)
        details?.invoke(this)
        val decided = decision?.let { made -> labelOf(decision = made, style = style) }.orEmpty()
        Row(
            modifier = Modifier.fillMaxWidth().announcedOnChange(decided),
            horizontalArrangement = Arrangement.spacedBy(style.actionGap, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (decision == null) Choice(request = request, requestId = requestId, onDecide = onDecide, style = style)
            decision?.let { made -> Decided(decision = made, style = style) }
        }
    }
}

@Composable
private fun Choice(request: String, requestId: Any, onDecide: (Decision) -> Unit, style: ConfirmationStyle) {
    val guard = rememberPressGuard(subject = requestId to request, isRestingAtFirst = true)
    var isDecided by remember(requestId) { mutableStateOf(false) }
    val decide = { decision: Decision ->
        guard.act {
            isDecided = true
            onDecide(decision)
        }
    }
    val guarded = Modifier.guardedBy(guard)
    Button(
        onClick = { decide(Decision.Rejected) },
        modifier = guarded,
        enabled = !isDecided,
        style = style.rejectButton,
    ) { Text(text = style.rejectLabel) }
    Button(
        onClick = { decide(Decision.Approved) },
        modifier = guarded,
        enabled = !isDecided,
        style = style.approveButton,
    ) { Text(text = style.approveLabel) }
}

@Composable
private fun Decided(decision: Decision, style: ConfirmationStyle) {
    val isApproved = decision == Decision.Approved
    val color = style.approvedColor.takeIf { isApproved } ?: style.rejectedColor
    val icon = style.approvedIcon.takeIf { isApproved } ?: style.rejectedIcon
    StateMark(icon = icon, color = color, size = style.iconSize, spin = null)
    Text(text = labelOf(decision = decision, style = style), style = style.requestStyle, color = color)
}

private fun labelOf(decision: Decision, style: ConfirmationStyle): String = when (decision) {
    Decision.Approved -> style.approvedLabel
    Decision.Rejected -> style.rejectedLabel
}

internal fun defaultConfirmationStyle(theme: Theme): ConfirmationStyle {
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val texts = AiTexts.confirmation
    val buttons = ButtonStyles.Default
    val body = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    return ConfirmationStyle(
        container = theme.colors.surface.raised,
        border = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
        shape = theme.radii.shape(theme.radii.md),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 2f),
        icon = Lucide.ShieldCheck,
        iconSize = theme.sizes.sm.icon,
        iconColor = theme.colors.status.warning.content,
        title = texts.title.text(theme.formats),
        titleStyle = body.copy(fontWeight = FontWeight.Medium),
        requestStyle = body,
        requestColor = theme.colors.content.default,
        approveLabel = texts.approve.text(theme.formats),
        rejectLabel = texts.reject.text(theme.formats),
        approveButton = buttons.resolve(theme, ButtonVariant.Default, ButtonSize.Sm),
        rejectButton = buttons.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm),
        actionGap = theme.spacing(steps = 2f),
        approvedLabel = texts.approved.text(theme.formats),
        rejectedLabel = texts.rejected.text(theme.formats),
        approvedIcon = Lucide.CircleCheck,
        rejectedIcon = Lucide.CircleX,
        approvedColor = theme.colors.status.success.content,
        rejectedColor = theme.colors.status.critical.content,
    )
}
