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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.drive.internal.remote.RemotePost
import com.davils.kiro.platform.web.drive.internal.remote.RemoteReader
import kotlinx.coroutines.CompletableDeferred

internal class FakePost(private val gate: CompletableDeferred<Unit> = CompletableDeferred(Unit)) : RemotePost {
    val served: MutableList<String> = mutableListOf()

    override fun tell(message: RemoteMessage) {
        note(message)
    }

    override suspend fun deliver(message: () -> RemoteMessage?) {
        message()?.let(::note)
        gate.await()
    }

    private fun note(message: RemoteMessage) {
        val bytes = message.sealed()
        val reader = RemoteReader(bytes.copyOfRange(fromIndex = Int.SIZE_BYTES + 1, toIndex = bytes.size))
        val id = reader.number()
        served += "$id ${"found".takeIf { reader.flag() } ?: "missing"}"
    }
}
