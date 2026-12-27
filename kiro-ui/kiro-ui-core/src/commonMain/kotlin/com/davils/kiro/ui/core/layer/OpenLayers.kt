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

package com.davils.kiro.ui.core.layer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kore.core.annotation.DavilsInternal

/**
 * The [OpenLayers] above the content, or `null` outside of a theme provider.
 *
 * @since 1.0.0
 */
@DavilsInternal
public val LocalOpenLayers: ProvidableCompositionLocal<OpenLayers?> = staticCompositionLocalOf { null }

/**
 * Counts the layers with a focus of their own, such as dialogs and menus, that lie over a content. What the operating
 * system draws or carries out beside Compose, such as a web page or the menu bar of macOS, rests meanwhile.
 *
 * @since 1.0.0
 */
@DavilsInternal
@Stable
public class OpenLayers internal constructor() {
    private var modals: Int by mutableIntStateOf(0)
    private var others: Int by mutableIntStateOf(0)

    /**
     * Whether a layer lies over the content that has to be answered first, such as a dialog.
     *
     * @since 1.0.0
     */
    public val isBlocked: Boolean get() = modals > 0

    /**
     * Whether a layer lies over the content. Read it in a composition to follow it.
     *
     * @since 1.0.0
     */
    public val isCovered: Boolean get() = isBlocked || others > 0

    internal fun change(isModal: Boolean, amount: Int) {
        if (isModal) modals += amount
        if (!isModal) others += amount
    }
}

/**
 * Tells the [OpenLayers] around it that a layer is open for as long as it is composed.
 *
 * @param isModal whether the layer has to be answered before anything else.
 * @param isFocusable whether the layer takes the focus; one that does not leaves the content below alone.
 * @return the layers above the content of this one, to be provided to that content as [LocalOpenLayers].
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun openLayer(isModal: Boolean, isFocusable: Boolean = true): OpenLayers {
    val below = LocalOpenLayers.current
    DisposableEffect(key1 = below, key2 = isModal, key3 = isFocusable) {
        if (isFocusable) below?.change(isModal = isModal, amount = 1)
        onDispose { if (isFocusable) below?.change(isModal = isModal, amount = -1) }
    }
    return remember { OpenLayers() }
}
