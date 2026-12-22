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

package com.davils.kiro.ui.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.focus.focusAnchor

/**
 * A marker on a [Map] at [point]: by default a pin in the accent color whose tip lies on the point.
 *
 * A marker with an [onClick] or a [popup] is a button; a click shows or hides the popup above the marker, and Escape
 * hides it. A screen reader hears [contentDescription] as the name of the marker.
 *
 * @param point the place of the marker.
 * @param contentDescription the name of the marker, for a screen reader, such as the name of the place.
 * @param modifier the modifier of the marker.
 * @param onClick called when the marker is clicked, or `null` for none.
 * @param popup the content of the popup above the marker, or `null` for none.
 * @param content the look of the marker, whose bottom edge stands on the point.
 * @since 1.0.0
 */
@Composable
public fun MapScope.Marker(
    point: GeoPoint,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    popup: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val style = mapViewStyle()
    var isOpen by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val isPressable = onClick != null || popup != null
    val clicking = Modifier.clickable(interactionSource = source, indication = null, role = Role.Button) {
        isOpen = !isOpen
        onClick?.invoke()
    }
    val closing = Modifier.onKeyEvent { event ->
        val isClosing = event.key == Key.Escape && event.type == KeyEventType.KeyDown && isOpen
        if (isClosing) isOpen = false
        if (isClosing) requester.requestFocus()
        isClosing
    }
    val press = Modifier
        .focusOutline(source = source, shape = CircleShape)
        .focusRequester(requester)
        .focusAnchor()
        .then(clicking)
    val named = Modifier.semantics { this.contentDescription = contentDescription }
    val target = Modifier.sizeIn(minWidth = style.markerTarget, minHeight = style.markerTarget)
    val pressing = press.takeIf { isPressable } ?: Modifier
    Column(
        modifier = modifier.at(point).then(closing),
        verticalArrangement = Arrangement.spacedBy(style.popupGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isOpen && popup != null) MarkerPopup(style = style, content = popup)
        Box(modifier = target.then(pressing).then(named), contentAlignment = Alignment.BottomCenter) {
            if (content == null) MapPin(style = style)
            content?.invoke()
        }
    }
}

@Composable
private fun MarkerPopup(style: MapStyle, content: @Composable () -> Unit) {
    val panel = Modifier
        .surface(shape = style.popupShape, color = style.popupColor, border = style.popupBorder)
        .padding(style.popupPadding)
    Box(modifier = panel) { content() }
}
