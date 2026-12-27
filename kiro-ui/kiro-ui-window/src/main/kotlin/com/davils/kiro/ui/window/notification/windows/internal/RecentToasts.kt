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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kore.core.annotation.DavilsInternal

internal class RecentToasts {
    private val toasts: LinkedHashMap<String, ExpectedToast> = LinkedHashMap()

    val tags: List<String>
        @Synchronized get() = toasts.keys.toList()

    @Synchronized
    operator fun get(tag: String): ExpectedToast? = toasts[tag]

    @Synchronized
    operator fun set(tag: String, toast: ExpectedToast) {
        toasts.remove(tag)
        toasts[tag] = toast
        if (toasts.size > LIMIT) toasts.remove(toasts.keys.first())
    }

    @Synchronized
    fun remove(tag: String) {
        toasts.remove(tag)
    }

    companion object {
        const val LIMIT: Int = 256
    }
}
