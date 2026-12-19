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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kore.core.annotation.DavilsInternal

private const val PLAIN: String = "plain"

internal fun categoryIdOf(buttons: List<NotificationButton>): String {
    val parts = buttons.flatMap { button -> listOf(button.id, button.label) }
    val id = parts.joinToString(separator = "") { part -> "${part.length}:$part" }
    return id.ifEmpty { PLAIN }
}
