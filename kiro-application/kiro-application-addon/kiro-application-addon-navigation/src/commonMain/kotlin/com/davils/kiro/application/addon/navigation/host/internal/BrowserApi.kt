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

package com.davils.kiro.application.addon.navigation.host.internal

internal interface BrowserApi {
    val location: String

    val marker: Int?

    fun push(marker: Int, url: String): Boolean

    fun replace(marker: Int, url: String): Boolean

    fun go(delta: Int): Boolean

    fun retitle(text: String)

    fun takeFocus()

    fun listen(onPop: (marker: Int?) -> Unit): () -> Unit
}
