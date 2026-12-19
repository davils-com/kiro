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

package com.davils.kiro.ui.core.translation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.TextDirection

/**
 * Provides a language and its formats to its content, which is laid out in the direction the language is written in;
 * [com.davils.kiro.translation.core.locale.Language.Root] leaves the direction as it is.
 *
 * Place it around the [com.davils.kiro.ui.core.ThemeProvider] of a window, so that the fonts choose the glyphs of the
 * language. An application of Kiro does so for every window itself.
 *
 * @param formats the language and the formats.
 * @param content the content.
 * @since 1.0.0
 */
@Composable
public fun FormatsProvider(formats: Formats, content: @Composable () -> Unit) {
    val written = when (formats.direction) {
        TextDirection.LeftToRight -> LayoutDirection.Ltr
        TextDirection.RightToLeft -> LayoutDirection.Rtl
    }
    val direction = written.takeUnless { formats.language == Language.Root } ?: LocalLayoutDirection.current
    CompositionLocalProvider(LocalFormats provides formats, LocalLayoutDirection provides direction, content = content)
}
