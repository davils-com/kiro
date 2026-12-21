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

package com.davils.kiro.ui.ai.checkpoint

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CheckpointStyle] of a [Checkpoint] for a theme.
 *
 * Register your own under [CheckpointStyleKey] in the component styles of a theme to change every checkpoint.
 *
 * @since 1.0.0
 */
public fun interface CheckpointStyles {
    /**
     * Returns the style of a checkpoint.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a checkpoint.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CheckpointStyle

    /**
     * Holds the default checkpoint styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default checkpoint styles: the bookmark of Lucide in the subtle color, a small ghost button and the line
         * of the separator, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: CheckpointStyles = CheckpointStyles(::defaultCheckpointStyle)
    }
}

/**
 * The key of the checkpoint styles in the component styles of a theme, named `checkpoint`.
 *
 * @since 1.0.0
 */
public val CheckpointStyleKey: StyleKey<CheckpointStyles> = StyleKey(
    name = "checkpoint",
) { _ -> CheckpointStyles.Default }

/**
 * Returns the checkpoint style of the current theme.
 *
 * @return the style that the [CheckpointStyles] registered under [CheckpointStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun checkpointStyle(): CheckpointStyle = CheckpointStyleKey.current.resolve(Theme.current)
