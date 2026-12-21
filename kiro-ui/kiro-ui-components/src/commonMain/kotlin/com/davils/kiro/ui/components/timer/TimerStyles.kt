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

package com.davils.kiro.ui.components.timer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TimerStyle] of a [Timer] for a theme.
 *
 * Register your own under [TimerStyleKey] in the component styles of a theme to change every timer.
 *
 * @since 1.0.0
 */
public fun interface TimerStyles {
    /**
     * Returns the style of a timer.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the numbers.
     * @return the style of a timer.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: TimerSize): TimerStyle

    /**
     * Holds the default timer styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default timer styles: numbers with digits of equal width above subtle labels, sized by the type scale,
         * with labels and spoken texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TimerStyles = TimerStyles(::defaultTimerStyle)
    }
}

/**
 * The key of the timer styles in the component styles of a theme, named `timer`.
 *
 * @since 1.0.0
 */
public val TimerStyleKey: StyleKey<TimerStyles> = StyleKey(name = "timer") { _ -> TimerStyles.Default }

/**
 * Returns the timer style of the current theme.
 *
 * @param size the size of the numbers.
 * @return the style that the [TimerStyles] registered under [TimerStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun timerStyle(size: TimerSize = TimerSize.Default): TimerStyle = TimerStyleKey.current.resolve(theme, size)
