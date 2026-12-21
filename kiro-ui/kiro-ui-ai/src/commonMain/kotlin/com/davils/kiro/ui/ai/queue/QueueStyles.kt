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

package com.davils.kiro.ui.ai.queue

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [QueueStyle] of a [Queue] for a theme.
 *
 * Register your own under [QueueStyleKey] in the component styles of a theme to change every queue.
 *
 * @since 1.0.0
 */
public fun interface QueueStyles {
    /**
     * Returns the style of a queue.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a queue.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): QueueStyle

    /**
     * Holds the default queue styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default queue styles: a raised panel with a hairline, headers with the chevrons of Lucide and a secondary
         * count, circles of Lucide as marks and ghost icon buttons as actions, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: QueueStyles = QueueStyles(::defaultQueueStyle)
    }
}

/**
 * The key of the queue styles in the component styles of a theme, named `queue`.
 *
 * @since 1.0.0
 */
public val QueueStyleKey: StyleKey<QueueStyles> = StyleKey(name = "queue") { _ -> QueueStyles.Default }

/**
 * Returns the queue style of the current theme.
 *
 * @return the style that the [QueueStyles] registered under [QueueStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun queueStyle(): QueueStyle = QueueStyleKey.current.resolve(Theme.current)
