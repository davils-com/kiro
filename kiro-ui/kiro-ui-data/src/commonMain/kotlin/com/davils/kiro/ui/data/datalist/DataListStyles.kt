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

package com.davils.kiro.ui.data.datalist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [DataListStyle] of a [DataList] for a theme.
 *
 * Register your own under [DataListStyleKey] in the component styles of a theme to change every data list.
 *
 * @since 1.0.0
 */
public fun interface DataListStyles {
    /**
     * Returns the style of a data list.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a data list.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DataListStyle

    /**
     * Holds the default data list styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default data list styles: subtle labels in a column of their own, strong values, small text and no lines.
         *
         * @since 1.0.0
         */
        public val Default: DataListStyles = DataListStyles(::defaultDataListStyle)
    }
}

/**
 * The key of the data list styles in the component styles of a theme, named `data-list`.
 *
 * @since 1.0.0
 */
public val DataListStyleKey: StyleKey<DataListStyles> = StyleKey(name = "data-list") { _ -> DataListStyles.Default }

/**
 * Returns the data list style of the current theme.
 *
 * @return the style that the [DataListStyles] registered under [DataListStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dataListStyle(): DataListStyle = DataListStyleKey.current.resolve(theme)
