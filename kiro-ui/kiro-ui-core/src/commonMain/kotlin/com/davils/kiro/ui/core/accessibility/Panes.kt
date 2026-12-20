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

package com.davils.kiro.ui.core.accessibility

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.accessibility.internal.PaneElement

/**
 * Marks this element as a part of the window of its own, such as a dialog or a popover, and lets a screen reader say
 * its title when it opens.
 *
 * @param title the title, or `null` while it has none.
 * @param description what a screen reader says after the title, such as the question of an alert.
 * @param isModal whether nothing outside of the pane can be used while it is open.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.pane(title: String?, description: String? = null, isModal: Boolean = false): Modifier =
    this.then(PaneElement(title = title, description = description, isModal = isModal))
