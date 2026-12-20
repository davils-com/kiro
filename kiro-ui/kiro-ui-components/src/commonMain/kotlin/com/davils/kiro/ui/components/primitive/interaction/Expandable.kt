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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics

internal fun Modifier.expandable(
    isExpanded: Boolean,
    enabled: Boolean = true,
    onExpandedChange: (Boolean) -> Unit,
): Modifier {
    if (!enabled) return this
    val toggled = {
        onExpandedChange(!isExpanded)
        true
    }
    return semantics {
        if (isExpanded) collapse(action = toggled)
        if (!isExpanded) expand(action = toggled)
    }
}
