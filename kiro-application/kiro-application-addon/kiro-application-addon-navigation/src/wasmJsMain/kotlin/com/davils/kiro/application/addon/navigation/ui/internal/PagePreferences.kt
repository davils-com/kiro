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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.navigation.ui.internal

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kiro.ui.core.accessibility.SystemPalette
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

private const val MORE_CONTRAST: String = "(prefers-contrast: more)"

private const val FORCED_COLORS: String = "(forced-colors: active)"

private const val LESS_MOTION: String = "(prefers-reduced-motion: reduce)"

private const val NORMAL_SIZE: Double = 16.0

private val sizes: ClosedFloatingPointRange<Double> = 8.0..48.0

internal object PagePreferences : PreferenceSource {
    override fun watch(): Flow<AccessibilityPreferences?> {
        val found = callbackFlow {
            val changed = { val _ = trySend(current()) }
            val queries = listOf(MORE_CONTRAST, FORCED_COLORS, LESS_MOTION)
            val stops = queries.map { query -> listen(query, changed) }
            changed()
            awaitClose { stops.forEach(::stop) }
        }
        return found.distinctUntilChanged()
    }

    override fun toString(): String = "PagePreferences"

    private fun current(): AccessibilityPreferences {
        val isForced = matches(FORCED_COLORS)
        val isStrong = isForced || matches(MORE_CONTRAST)
        val size = rootFontSize().takeIf { found -> found in sizes } ?: NORMAL_SIZE
        return AccessibilityPreferences(
            contrast = Contrast.High.takeIf { isStrong } ?: Contrast.Standard,
            isMotionReduced = matches(LESS_MOTION),
            textScale = (size / NORMAL_SIZE).toFloat(),
            palette = palette().takeIf { isForced },
        )
    }

    private fun palette(): SystemPalette = SystemPalette(
        background = colorOf("Canvas"),
        foreground = colorOf("CanvasText"),
        control = colorOf("ButtonFace"),
        controlForeground = colorOf("ButtonText"),
        highlight = colorOf("Highlight"),
        highlightForeground = colorOf("HighlightText"),
        disabledForeground = colorOf("GrayText"),
    )

    private fun colorOf(name: String): Color = Color(systemColor(name))
}

@JsFun("(query) => window.matchMedia(query).matches")
private external fun matches(query: String): Boolean

@JsFun(
    """(query, listener) => {
        const media = window.matchMedia(query);
        const handler = () => listener();
        media.addEventListener('change', handler);
        return () => media.removeEventListener('change', handler);
    }""",
)
private external fun listen(query: String, listener: () -> Unit): JsAny

@JsFun("(stop) => stop()")
private external fun stop(stop: JsAny)

@JsFun("() => parseFloat(getComputedStyle(document.documentElement).fontSize) || 16")
private external fun rootFontSize(): Double

@JsFun(
    """(name) => {
        const canvas = document.createElement('canvas');
        canvas.width = canvas.height = 1;
        const probe = document.createElement('span');
        probe.style.color = name;
        document.body.appendChild(probe);
        const context = canvas.getContext('2d');
        context.fillStyle = getComputedStyle(probe).color;
        probe.remove();
        context.fillRect(0, 0, 1, 1);
        const [red, green, blue] = context.getImageData(0, 0, 1, 1).data;
        return (255 << 24) | (red << 16) | (green << 8) | blue;
    }""",
)
private external fun systemColor(name: String): Int
