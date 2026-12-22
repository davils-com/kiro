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

package com.davils.kiro.application.addon.system.internal

internal interface BrowserPage {
    val isPresent: Boolean

    val hasLifecycle: Boolean

    val hasNetwork: Boolean

    val hasWakeLock: Boolean

    fun listen(target: PageTarget, event: String, listener: (isKept: Boolean) -> Unit): AutoCloseable?

    fun isOnline(): Boolean?

    fun connectionType(): String?

    fun languages(): List<String>

    fun timeZone(): String?

    suspend fun wakeLock(): AutoCloseable?
}
