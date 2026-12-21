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

package com.davils.kiro.ui.ai.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PlanStyle] of a [Plan] for a theme.
 *
 * Register your own under [PlanStyleKey] in the component styles of a theme to change every plan.
 *
 * @since 1.0.0
 */
public fun interface PlanStyles {
    /**
     * Returns the style of a plan.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a plan.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PlanStyle

    /**
     * Holds the default plan styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default plan styles: a card on the raised surface with a hairline border, a strong title, numbered steps,
         * and texts that turn between the strong and the subtle content color while the plan streams and stay still
         * when the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: PlanStyles = PlanStyles(::defaultPlanStyle)
    }
}

/**
 * The key of the plan styles in the component styles of a theme, named `plan`.
 *
 * @since 1.0.0
 */
public val PlanStyleKey: StyleKey<PlanStyles> = StyleKey(name = "plan") { _ -> PlanStyles.Default }

/**
 * Returns the plan style of the current theme.
 *
 * @return the style that the [PlanStyles] registered under [PlanStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun planStyle(): PlanStyle = PlanStyleKey.current.resolve(theme)
