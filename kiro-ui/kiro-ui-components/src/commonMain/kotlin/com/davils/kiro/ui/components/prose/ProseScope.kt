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

package com.davils.kiro.ui.components.prose

import androidx.compose.runtime.Immutable

/**
 * The scope of the blocks of a [Prose], which hands them its style: [Heading], [Paragraph], [BulletList],
 * [NumberedList], [Quote], [Code] and [Rule].
 *
 * @since 1.0.0
 */
@Immutable
public interface ProseScope {
    /**
     * The style of the prose the blocks belong to.
     *
     * @since 1.0.0
     */
    public val style: ProseStyle
}
