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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbStyle

/**
 * The look of a [HistoryBreadcrumb].
 *
 * @property breadcrumb the style of the breadcrumb.
 * @property maxItems the most pages shown before the earlier ones fold into an ellipsis; at least two.
 * @since 1.0.0
 */
@Immutable
public class HistoryBreadcrumbStyle(
    public val breadcrumb: BreadcrumbStyle,
    public val maxItems: Int,
) {
    /**
     * Returns a copy of this [HistoryBreadcrumbStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        breadcrumb: BreadcrumbStyle = this.breadcrumb,
        maxItems: Int = this.maxItems,
    ): HistoryBreadcrumbStyle = HistoryBreadcrumbStyle(
        breadcrumb = breadcrumb,
        maxItems = maxItems,
    )

    override fun equals(other: Any?): Boolean = other is HistoryBreadcrumbStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HistoryBreadcrumbStyle(" +
        "breadcrumb=$breadcrumb, " +
        "maxItems=$maxItems)"

    private fun values(): List<Any?> = listOf(
        breadcrumb,
        maxItems,
    )
}
