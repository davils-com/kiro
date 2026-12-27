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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.ai.inlinecitation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.ai.sources.addressTextOf
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.components.tooltip.TooltipStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kore.core.annotation.DavilsInternal

private const val PILL_PERCENT: Int = 50
private const val CARD_STEPS: Float = 72f

/**
 * Cites the sources of a passage of an answer with a small pill that names the site of the first source and the
 * number of the others, and shows a card with the title, the description and the quote of one source while the pointer
 * is over the pill or the pill has the keyboard focus.
 *
 * With more than one source, the card pages through them with its buttons, and the Left and Right arrow keys page
 * while the pill has the focus; the shown source is said to a screen reader when it changes. Nothing is opened: a
 * press on the pill hands the source that was shown when it began to [onSourceClick]. An empty list shows nothing.
 *
 * The site is the host a browser would open. A web address without a host that can be read, such as one without its
 * two slashes, is shown itself; a source that is no page of the web goes by its title.
 *
 * @param sources the sources of the passage, in their order.
 * @param modifier the modifier of the pill.
 * @param onSourceClick called with the shown source when the pill is pressed, or `null` for a pill that cannot be
 * pressed.
 * @param style the look and the texts of the citation.
 * @since 1.0.0
 */
@Composable
public fun InlineCitation(
    sources: List<Source>,
    modifier: Modifier = Modifier,
    onSourceClick: ((Source) -> Unit)? = null,
    style: InlineCitationStyle = inlineCitationStyle(),
) {
    val cited = sources.toList()
    if (cited.isEmpty()) return
    var index by remember(cited) { mutableIntStateOf(0) }
    val shown = cited[index]
    val count = cited.size
    val label = style.label(index + 1, count, shown.title)
    val page = { step: Int -> index = (index + step).mod(count) }
    Tooltip(
        tooltip = { SourceCard(source = shown, index = index, count = count, onPage = page, style = style) },
        modifier = modifier,
        label = label,
        style = style.tooltip,
    ) {
        val click = onSourceClick
        Pill(sources = cited, shown = shown, label = label, onPage = page, onSourceClick = click, style = style)
    }
}

@Composable
private fun Pill(
    sources: List<Source>,
    shown: Source,
    label: String,
    onPage: (Int) -> Unit,
    onSourceClick: ((Source) -> Unit)?,
    style: InlineCitationStyle,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isPressed by source.collectIsPressedAsState()
    val hovered = style.pillHoverColor.takeIf { isHovered } ?: style.pillColor
    val color = style.pillPressedColor.takeIf { isPressed } ?: hovered
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val previous = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
    val next = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
    val steps = mapOf(previous to -1, next to 1)
    val keys = Modifier.onPreviewKeyEvent { event ->
        val step = steps[event.key] ?: 0
        val isPaging = event.type == KeyEventType.KeyDown && isPlain(event) && step != 0 && sources.size > 1
        if (isPaging) onPage(step)
        isPaging
    }
    val guard = rememberPressGuard(subject = shown, canRest = false)
    val press = onSourceClick?.let { click ->
        Modifier.guardedBy(guard).clickable(interactionSource = source, indication = null, role = Role.Button) {
            guard.act { click(shown) }
        }
    }
    val host = siteOf(sources.first())
    val text = host.takeIf { sources.size == 1 } ?: "$host ${style.more(sources.size - 1)}"
    Text(
        text = text,
        modifier = Modifier
            .announcedOnChange(label)
            .then(keys)
            .focusOutline(source = source, shape = style.pillShape)
            .hoverable(interactionSource = source)
            .pointerHoverIcon(PointerIcon.Hand.takeIf { onSourceClick != null } ?: PointerIcon.Default)
            .then(press ?: Modifier.focusable(interactionSource = source))
            .background(color = color, shape = style.pillShape)
            .padding(horizontal = style.pillHorizontalPadding, vertical = style.pillVerticalPadding),
        style = style.pillTextStyle,
        color = style.pillTextColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun siteOf(source: Source): String {
    val unread = addressTextOf(source.address).takeIf { isWebAddress(source.address) } ?: source.title
    return hostOf(source.address).ifEmpty { unread }
}

private fun isPlain(event: KeyEvent): Boolean =
    !event.isAltPressed && !event.isCtrlPressed && !event.isMetaPressed && !event.isShiftPressed

@Composable
private fun SourceCard(source: Source, index: Int, count: Int, onPage: (Int) -> Unit, style: InlineCitationStyle) {
    Column(
        modifier = Modifier.width(style.cardWidth.scaledWithText()),
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        val gap = Arrangement.spacedBy(style.cardGap)
        Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = hostOf(source.address).ifEmpty { addressTextOf(source.address) },
                modifier = Modifier.weight(1f),
                style = style.pagerStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (count > 1) {
                PagerButton(icon = style.previousIcon, label = style.previousLabel, style = style) { onPage(-1) }
                Text(text = style.page(index + 1, count), style = style.pagerStyle)
                PagerButton(icon = style.nextIcon, label = style.nextLabel, style = style) { onPage(1) }
            }
        }
        Text(text = source.title, style = style.titleStyle)
        if (source.description.isNotEmpty()) Text(text = source.description, style = style.descriptionStyle)
        if (source.quote.isNotEmpty()) {
            Text(text = source.quote, style = style.descriptionStyle.copy(fontStyle = FontStyle.Italic))
        }
    }
}

@Composable
private fun PagerButton(icon: IconGraphic, label: String, style: InlineCitationStyle, onClick: () -> Unit) {
    Icon(
        icon = icon,
        contentDescription = label,
        modifier = Modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(role = Role.Button, onClick = onClick)
            .mirroredInRtl(),
        style = IconStyle(size = style.pagerIconSize.scaledWithText()),
    )
}

internal fun defaultInlineCitationStyle(theme: Theme): InlineCitationStyle {
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val small = TextStyle(fontFamily = sans, fontSize = scale.xs.fontSize, lineHeight = scale.xs.lineHeight)
    val text = InlineCitationText(theme.formats)
    val texts = AiTexts.inlineCitation
    return InlineCitationStyle(
        pillColor = theme.colors.fill.soft,
        pillHoverColor = theme.colors.fill.hover,
        pillPressedColor = theme.colors.fill.pressed,
        pillShape = RoundedCornerShape(percent = PILL_PERCENT),
        pillHorizontalPadding = theme.spacing(steps = 2f),
        pillVerticalPadding = theme.spacing(steps = 0.5f),
        pillTextStyle = small.copy(fontWeight = FontWeight.Medium),
        pillTextColor = theme.colors.content.default,
        more = text::more,
        tooltip = TooltipStyles.Default.resolve(theme),
        cardWidth = theme.spacing(steps = CARD_STEPS),
        cardGap = theme.spacing(steps = 1.5f),
        page = text::page,
        label = text::label,
        previousIcon = Lucide.ChevronLeft,
        nextIcon = Lucide.ChevronRight,
        previousLabel = texts.previous.text(theme.formats),
        nextLabel = texts.next.text(theme.formats),
        pagerIconSize = theme.sizes.sm.icon,
        pagerStyle = small,
        titleStyle = small.copy(fontWeight = FontWeight.SemiBold),
        descriptionStyle = small,
    )
}
