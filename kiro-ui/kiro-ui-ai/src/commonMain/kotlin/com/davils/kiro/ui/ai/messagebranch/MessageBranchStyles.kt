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

package com.davils.kiro.ui.ai.messagebranch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MessageBranchStyle] of a [MessageBranch] for a theme.
 *
 * Register your own under [MessageBranchStyleKey] in the component styles of a theme to change every message branch.
 *
 * @since 1.0.0
 */
public fun interface MessageBranchStyles {
    /**
     * Returns the style of a message branch.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a message branch.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MessageBranchStyle

    /**
     * Holds the default message branch styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default message branch styles: ghost icon buttons with chevrons of Lucide and the position in the small
         * subtle text of the theme, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: MessageBranchStyles = MessageBranchStyles(::defaultMessageBranchStyle)
    }
}

/**
 * The key of the message branch styles in the component styles of a theme, named `message-branch`.
 *
 * @since 1.0.0
 */
public val MessageBranchStyleKey: StyleKey<MessageBranchStyles> = StyleKey(
    name = "message-branch",
) { _ -> MessageBranchStyles.Default }

/**
 * Returns the message branch style of the current theme.
 *
 * @return the style that the [MessageBranchStyles] registered under [MessageBranchStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun messageBranchStyle(): MessageBranchStyle = MessageBranchStyleKey.current.resolve(Theme.current)
