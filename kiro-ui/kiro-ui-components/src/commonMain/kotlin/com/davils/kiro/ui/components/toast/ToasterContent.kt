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

package com.davils.kiro.ui.components.toast

import androidx.compose.runtime.Immutable

@Immutable
internal data class ToasterContent(
    val latest: Long = 0,
    val toasts: List<Toast> = emptyList(),
    val leaving: Set<ToastId> = emptySet(),
)

internal fun ToasterContent.without(id: ToastId): ToasterContent =
    copy(toasts = toasts.filterNot { toast -> toast.id == id }, leaving = leaving - id)
