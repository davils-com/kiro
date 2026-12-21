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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [VoiceSelectorStyle] of a [VoiceSelector] for a theme.
 *
 * Register your own under [VoiceSelectorStyleKey] in the component styles of a theme to change every voice selector.
 *
 * @since 1.0.0
 */
public fun interface VoiceSelectorStyles {
    /**
     * Returns the style of a voice selector.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a voice selector.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): VoiceSelectorStyle

    /**
     * Holds the default voice selector styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default voice selector styles: the dialog and the search field of the theme, rows in the sizes of the
         * theme with the hover fill as highlight, outlined badges, a ghost preview button and the icons of Lucide,
         * named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: VoiceSelectorStyles = VoiceSelectorStyles(::defaultVoiceSelectorStyle)
    }
}

/**
 * The key of the voice selector styles in the component styles of a theme, named `voice-selector`.
 *
 * @since 1.0.0
 */
public val VoiceSelectorStyleKey: StyleKey<VoiceSelectorStyles> = StyleKey(
    name = "voice-selector",
) { _ -> VoiceSelectorStyles.Default }

/**
 * Returns the voice selector style of the current theme.
 *
 * @return the style that the [VoiceSelectorStyles] registered under [VoiceSelectorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun voiceSelectorStyle(): VoiceSelectorStyle = VoiceSelectorStyleKey.current.resolve(Theme.current)
