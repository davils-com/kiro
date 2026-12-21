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

package com.davils.kiro.ui.ai.persona

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PersonaStyle] of a [Persona] for a theme.
 *
 * Register your own under [PersonaStyleKey] in the component styles of a theme to change every persona.
 *
 * @since 1.0.0
 */
public fun interface PersonaStyles {
    /**
     * Returns the style of a persona.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a persona.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PersonaStyle

    /**
     * Holds the default persona styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of personas: a flat disc on the soft accent with a solid ring and dots, named in the
         * language of the theme and still when its motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: PersonaStyles = PersonaStyles(::defaultPersonaStyle)
    }
}

/**
 * The key of the persona styles in the component styles of a theme, named `persona`.
 *
 * @since 1.0.0
 */
public val PersonaStyleKey: StyleKey<PersonaStyles> = StyleKey(name = "persona") { _ -> PersonaStyles.Default }

/**
 * Returns the persona style of the current theme.
 *
 * @return the style that the [PersonaStyles] registered under [PersonaStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun personaStyle(): PersonaStyle = PersonaStyleKey.current.resolve(Theme.current)
