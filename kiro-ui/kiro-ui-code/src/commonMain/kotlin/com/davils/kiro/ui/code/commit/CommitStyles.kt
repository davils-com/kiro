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

package com.davils.kiro.ui.code.commit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CommitStyle] of a [Commit] for a theme.
 *
 * Register your own under [CommitStyleKey] in the component styles of a theme to change every commit.
 *
 * @since 1.0.0
 */
public fun interface CommitStyles {
    /**
     * Returns the style of a commit.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a commit.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CommitStyle

    /**
     * Holds the default commit styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default commit styles: a raised card with a hairline border, the hash and the paths in the monospaced
         * font, the changes of the files in the status colors and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: CommitStyles = CommitStyles(::defaultCommitStyle)
    }
}

/**
 * The key of the commit styles in the component styles of a theme, named `commit`.
 *
 * @since 1.0.0
 */
public val CommitStyleKey: StyleKey<CommitStyles> = StyleKey(name = "commit") { _ -> CommitStyles.Default }

/**
 * Returns the commit style of the current theme.
 *
 * @return the style that the [CommitStyles] registered under [CommitStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun commitStyle(): CommitStyle = CommitStyleKey.current.resolve(theme)
