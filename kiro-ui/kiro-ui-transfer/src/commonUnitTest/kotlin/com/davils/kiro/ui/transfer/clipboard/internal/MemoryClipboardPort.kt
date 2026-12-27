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

package com.davils.kiro.ui.transfer.clipboard.internal

import androidx.compose.ui.graphics.ImageBitmap
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.content.EmptyBitmap
import com.davils.kore.core.outcome.Outcome

internal class MemoryClipboardPort(
    var parts: Map<String, String> = emptyMap(),
    var failure: ClipboardFailure? = null,
) : WebClipboardPort {
    var isEmptyingLater: Boolean = false
        private set

    val image: ImageBitmap = EmptyBitmap(width = 1, height = 1)

    override suspend fun types(): Outcome<Set<String>, ClipboardFailure> = answer { parts.keys }

    override suspend fun read(types: Set<String>): Outcome<Map<String, String>, ClipboardFailure> =
        answer { parts.filterKeys { type -> type in types } }

    override suspend fun write(parts: Map<String, String>): Outcome<Unit, ClipboardFailure> =
        answer { this.parts = parts }

    override fun emptyLater() {
        isEmptyingLater = true
    }

    override fun forget() {
        isEmptyingLater = false
    }

    override fun decode(png: String): ImageBitmap? = image.takeIf { png == PNG }

    override fun encode(image: ImageBitmap): String = PNG

    private inline fun <T> answer(call: () -> T): Outcome<T, ClipboardFailure> {
        val refused = failure ?: return Outcome.Success(call())
        return Outcome.Failure(refused)
    }

    companion object {
        const val PNG: String = "png"
    }
}
