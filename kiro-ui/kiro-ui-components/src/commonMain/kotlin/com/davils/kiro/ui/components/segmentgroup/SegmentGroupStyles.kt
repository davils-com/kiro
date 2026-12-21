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

package com.davils.kiro.ui.components.segmentgroup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SegmentGroupStyle] of a [SegmentGroup] for a theme.
 *
 * Register your own under [SegmentGroupStyleKey] in the component styles of a theme to change every segment group.
 *
 * @since 1.0.0
 */
public fun interface SegmentGroupStyles {
    /**
     * Returns the style of a segment group.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant whose look is resolved.
     * @param size the size of the group.
     * @return the style of a segment group.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: SegmentGroupVariant, size: SegmentGroupSize): SegmentGroupStyle

    /**
     * Holds the default segment group styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default segment group styles: heights, paddings and icons from the sizes of the theme, colors from its
         * roles and an indicator that follows the indicator motion.
         *
         * @since 1.0.0
         */
        public val Default: SegmentGroupStyles = SegmentGroupStyles(::defaultSegmentGroupStyle)
    }
}

/**
 * The key of the segment group styles in the component styles of a theme, named `segment-group`.
 *
 * @since 1.0.0
 */
public val SegmentGroupStyleKey: StyleKey<SegmentGroupStyles> = StyleKey(
    name = "segment-group",
) { _ -> SegmentGroupStyles.Default }

/**
 * Returns the segment group style of the current theme.
 *
 * @param variant the variant whose look is resolved.
 * @param size the size of the group.
 * @return the style that the [SegmentGroupStyles] registered under [SegmentGroupStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun segmentGroupStyle(
    variant: SegmentGroupVariant = SegmentGroupVariant.Default,
    size: SegmentGroupSize = SegmentGroupSize.Default,
): SegmentGroupStyle = SegmentGroupStyleKey.current.resolve(theme, variant, size)
