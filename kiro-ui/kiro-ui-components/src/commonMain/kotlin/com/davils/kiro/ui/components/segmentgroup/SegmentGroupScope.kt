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
import com.davils.kiro.ui.components.InlineScope

/**
 * The scope in which the content of a [SegmentGroup] declares its segments.
 *
 * @param T the type of the values that identify the segments.
 * @since 1.0.0
 */
public interface SegmentGroupScope<T> {
    /**
     * Declares a segment of the group, in the order of the calls.
     *
     * @param value the value that identifies the segment; the group shows it as chosen when it equals its selection.
     * @param enabled whether the segment can be chosen and focused.
     * @param content the content of the segment, a text, an icon or both.
     * @since 1.0.0
     */
    public fun segment(value: T, enabled: Boolean = true, content: @Composable InlineScope.() -> Unit)
}
