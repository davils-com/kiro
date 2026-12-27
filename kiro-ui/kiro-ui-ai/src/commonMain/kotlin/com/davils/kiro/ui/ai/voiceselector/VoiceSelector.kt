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

package com.davils.kiro.ui.ai.voiceselector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.ai.picker.PickerDefaults
import com.davils.kiro.ui.ai.picker.PickerDialog
import com.davils.kiro.ui.ai.picker.PickerEntry
import com.davils.kiro.ui.ai.picker.PickerLook
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Play
import com.davils.kiro.ui.icons.lucide.Square

/**
 * Shows a dialog that lists the voices the caller offers, grouped and searchable, and reports the one picked; each
 * row can play a sample of its voice through [preview].
 *
 * The search field holds the focus: typing filters the list by name, group and attributes, the arrow keys move the
 * highlight, which a screen reader says, Enter picks the highlighted voice and Escape closes the dialog. Picking a
 * voice closes the dialog too; the sample buttons can be reached with Tab.
 *
 * @param open whether the dialog is shown.
 * @param onOpenChange called with `false` when the dialog wants to close.
 * @param voices the voices to offer, listed in this order under their groups.
 * @param selected the [VoiceOption.id] of the chosen voice, which is marked, or `null` for none.
 * @param onSelect called with the voice that was picked.
 * @param modifier the modifier of the dialog.
 * @param preview plays the samples of the voices, or `null` to show no sample buttons.
 * @param style the look and the texts of the selector.
 * @since 1.0.0
 */
@Composable
public fun VoiceSelector(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    voices: List<VoiceOption>,
    selected: String?,
    onSelect: (VoiceOption) -> Unit,
    modifier: Modifier = Modifier,
    preview: VoicePreview? = null,
    style: VoiceSelectorStyle = voiceSelectorStyle(),
) {
    val byId = voices.associateBy { voice -> voice.id }
    val entries = voices.map { voice ->
        PickerEntry(key = voice.id, label = voice.label, group = voice.group, terms = voice.attributes)
    }
    PickerDialog(
        open = open,
        onOpenChange = { isOpen ->
            if (!isOpen && preview?.playing != null) preview.onPreview(null)
            onOpenChange(isOpen)
        },
        entries = entries,
        selected = selected,
        onSelect = { key -> onSelect(byId.getValue(key)) },
        modifier = modifier,
        look = lookOf(style),
    ) { key ->
        val voice = byId.getValue(key)
        preview?.let { sample -> PreviewButton(voice = voice, preview = sample, style = style) }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(style.rowGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = voice.label, style = style.textStyle, color = style.textColor)
                voice.attributes.forEach { attribute -> Badge(style = style.attribute) { Text(attribute) } }
            }
            voice.description?.let { line ->
                Text(text = line, style = style.descriptionStyle, color = style.descriptionColor)
            }
        }
    }
}

@Composable
private fun PreviewButton(voice: VoiceOption, preview: VoicePreview, style: VoiceSelectorStyle) {
    val isPlaying = preview.playing == voice.id
    val label = style.stopLabel.takeIf { isPlaying } ?: style.previewLabel(voice.label)
    val guard = rememberPressGuard(subject = isPlaying, canRest = false)
    Button(
        onClick = { guard.act { preview.onPreview(voice.id.takeUnless { isPlaying }) } },
        modifier = Modifier.guardedBy(guard).semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
        style = style.preview,
    ) {
        Icon(style.stopIcon.takeIf { isPlaying } ?: style.playIcon, IconPlacement.Inline)
    }
}

internal fun lookOf(style: VoiceSelectorStyle): PickerLook = PickerLook(
    dialog = style.dialog,
    search = style.search,
    listMaxHeight = style.listMaxHeight,
    listGap = style.listGap,
    headingStyle = style.headingStyle,
    headingColor = style.headingColor,
    headingPadding = style.headingPadding,
    rowShape = style.rowShape,
    rowHeight = style.rowHeight,
    rowPadding = style.rowPadding,
    rowGap = style.rowGap,
    rowHighlight = style.rowHighlight,
    checkIcon = style.checkIcon,
    checkColor = style.checkColor,
    iconSize = style.iconSize,
    focusRing = style.focusRing,
    emptyStyle = style.emptyStyle,
    emptyColor = style.emptyColor,
    title = style.title,
    placeholder = style.placeholder,
    emptyText = style.emptyText,
    results = style.results,
)

internal fun defaultVoiceSelectorStyle(theme: Theme): VoiceSelectorStyle {
    val parts = PickerDefaults(theme)
    val formats = theme.formats
    val texts = VoiceTexts(formats)
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return VoiceSelectorStyle(
        dialog = parts.dialog,
        search = parts.search,
        listMaxHeight = parts.listMaxHeight,
        listGap = parts.listGap,
        headingStyle = parts.headingStyle,
        headingColor = parts.headingColor,
        headingPadding = parts.headingPadding,
        rowShape = parts.rowShape,
        rowHeight = parts.rowHeight,
        rowPadding = parts.rowPadding,
        rowGap = parts.rowGap,
        rowHighlight = parts.rowHighlight,
        textStyle = parts.textStyle,
        textColor = parts.textColor,
        descriptionStyle = parts.descriptionStyle,
        descriptionColor = parts.descriptionColor,
        checkIcon = parts.checkIcon,
        checkColor = parts.checkColor,
        iconSize = parts.iconSize,
        focusRing = parts.focusRing,
        emptyStyle = parts.emptyStyle,
        emptyColor = parts.emptyColor,
        title = AiTexts.voiceSelector.title.text(formats),
        placeholder = AiTexts.voiceSelector.placeholder.text(formats),
        emptyText = AiTexts.voiceSelector.empty.text(formats),
        results = texts::results,
        attribute = theme.components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Outline),
        preview = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        playIcon = Lucide.Play,
        stopIcon = Lucide.Square,
        previewLabel = texts::preview,
        stopLabel = AiTexts.voiceSelector.stop.text(formats),
    )
}
