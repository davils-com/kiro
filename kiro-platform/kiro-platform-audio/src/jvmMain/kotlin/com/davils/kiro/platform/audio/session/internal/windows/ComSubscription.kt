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

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.ValueLayout

@DavilsPlatformBinding
internal class ComSubscription(
    private val target: ComObject,
    private val adding: Int,
    shape: String,
    action: (ComObject) -> Unit,
) {
    private val listener = ComListener(shape = shape, action = action)

    private val token: Long = builtOn(listener::close) {
        Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.JAVA_LONG)
            target.call(adding, listener.address, found)
            found.get(ValueLayout.JAVA_LONG, 0L)
        }
    }

    fun close() {
        listener.close()
        target.call(adding + 1, token)
    }
}
