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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.ui.transfer.content.internal

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import kotlinx.coroutines.await
import kotlin.js.Promise

internal class BrowserTransferFile(private val file: JsAny) : TransferFile {
    override val name: String get() = nameOf(file)

    override val size: DataSize get() = DataSize(sizeOf(file).toLong())

    override suspend fun readBytes(limit: DataSize): Outcome<ByteArray, TransferRefusal> {
        if (size > limit) return Outcome.Failure(TransferRefusal.TooLarge)
        val text = latinOf(file).await()
        return text?.let { latin -> Outcome.Success(bytesOf("$latin")) } ?: Outcome.Failure(TransferRefusal.Unreadable)
    }

    override fun toString(): String = "TransferFile"
}

internal fun bytesOf(latin: String): ByteArray = ByteArray(latin.length) { index -> latin[index].code.toByte() }

@JsFun("(file) => file.name")
private external fun nameOf(file: JsAny): String

@JsFun("(file) => file.size")
private external fun sizeOf(file: JsAny): Double

@JsFun(
    """(file) => file.arrayBuffer().then((buffer) => { const bytes = new Uint8Array(buffer); let text = "";
        for (let index = 0; index < bytes.length; index += 4096) {
        text += String.fromCharCode.apply(null, bytes.subarray(index, index + 4096)); }
        return text; }).catch(() => null)""",
)
private external fun latinOf(file: JsAny): Promise<JsString?>
