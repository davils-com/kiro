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

package com.davils.kiro.application.core.addon

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * The first extension of a point, which stays when it goes away: what an administrator enforced through the settings
 * holds on while the addon that brought them is not there, instead of giving way to what this addon does without them.
 *
 * Thread-safe.
 *
 * @param T the type of the extension.
 * @param extensions the extensions of the point.
 * @param own what counts as long as no extension came.
 * @constructor Follows [extensions].
 * @since 1.0.0
 */
@DavilsInternal
public class KeptExtension<T : Any>(private val extensions: Extensions<T>, own: T) {
    private val last: MutableStateFlow<T> = MutableStateFlow(own)

    /**
     * The extension that is there, or else the last one.
     *
     * @since 1.0.0
     */
    public val current: T get() = keptOf(extensions.values.value)

    /**
     * [current] and every one that follows it.
     *
     * @since 1.0.0
     */
    public val values: Flow<T> = extensions.values.map(::keptOf).distinctUntilChanged()

    /**
     * Returns a description with the extension it holds, for logs and debuggers.
     *
     * @since 1.0.0
     */
    override fun toString(): String = "KeptExtension(${last.value})"

    private fun keptOf(found: List<Extension<T>>): T {
        found.firstOrNull()?.let { extension -> last.value = extension.value }
        return last.value
    }
}
