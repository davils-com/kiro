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

package com.davils.kiro.ui.ai.artifact

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ArtifactStyle] of an [Artifact] for a theme.
 *
 * Register your own under [ArtifactStyleKey] in the component styles of a theme to change every artifact.
 *
 * @since 1.0.0
 */
public fun interface ArtifactStyles {
    /**
     * Returns the style of an artifact.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an artifact.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ArtifactStyle

    /**
     * Holds the default artifact styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of artifacts: a raised surface with a hairline border, a quiet header with ghost icon
         * buttons, sized from the controls of the theme and named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ArtifactStyles = ArtifactStyles(::defaultArtifactStyle)
    }
}

/**
 * The key of the artifact styles in the component styles of a theme, named `artifact`.
 *
 * @since 1.0.0
 */
public val ArtifactStyleKey: StyleKey<ArtifactStyles> = StyleKey(name = "artifact") { _ -> ArtifactStyles.Default }

/**
 * Returns the artifact style of the current theme.
 *
 * @return the style that the [ArtifactStyles] registered under [ArtifactStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun artifactStyle(): ArtifactStyle = ArtifactStyleKey.current.resolve(Theme.current)
