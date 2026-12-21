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

package com.davils.kiro.ui.ai.transcription

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TranscriptionStyle] of a [Transcription] for a theme.
 *
 * Register your own under [TranscriptionStyleKey] in the component styles of a theme to change every transcription.
 *
 * @since 1.0.0
 */
public fun interface TranscriptionStyles {
    /**
     * Returns the style of a transcription.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a transcription.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TranscriptionStyle

    /**
     * Holds the default transcription styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of transcriptions: quiet rows with the time in the tabular figures of the theme, the
         * segment at the current time on the soft accent, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TranscriptionStyles = TranscriptionStyles(::defaultTranscriptionStyle)
    }
}

/**
 * The key of the transcription styles in the component styles of a theme, named `transcription`.
 *
 * @since 1.0.0
 */
public val TranscriptionStyleKey: StyleKey<TranscriptionStyles> = StyleKey(
    name = "transcription",
) { _ -> TranscriptionStyles.Default }

/**
 * Returns the transcription style of the current theme.
 *
 * @return the style that the [TranscriptionStyles] registered under [TranscriptionStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun transcriptionStyle(): TranscriptionStyle = TranscriptionStyleKey.current.resolve(Theme.current)
