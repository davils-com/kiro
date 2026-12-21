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

package com.davils.kiro.ui.ai.speechinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SpeechInputStyle] of a [SpeechInput] for a theme.
 *
 * Register your own under [SpeechInputStyleKey] in the component styles of a theme to change every speech input.
 *
 * @since 1.0.0
 */
public fun interface SpeechInputStyles {
    /**
     * Returns the style of a speech input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a speech input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SpeechInputStyle

    /**
     * Holds the default speech input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of speech inputs: a round outline button with a microphone that turns into a filled accent
         * button with flat rings while it listens, sized from the controls of the theme and named in its language.
         *
         * @since 1.0.0
         */
        public val Default: SpeechInputStyles = SpeechInputStyles(::defaultSpeechInputStyle)
    }
}

/**
 * The key of the speech input styles in the component styles of a theme, named `speech-input`.
 *
 * @since 1.0.0
 */
public val SpeechInputStyleKey: StyleKey<SpeechInputStyles> = StyleKey(
    name = "speech-input",
) { _ -> SpeechInputStyles.Default }

/**
 * Returns the speech input style of the current theme.
 *
 * @return the style that the [SpeechInputStyles] registered under [SpeechInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun speechInputStyle(): SpeechInputStyle = SpeechInputStyleKey.current.resolve(Theme.current)
