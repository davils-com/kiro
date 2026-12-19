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

package com.davils.kiro.ui.transfer.awt.internal

import java.awt.datatransfer.DataFlavor

internal object ConcealedFlavors {
    private const val SECRET: String = "secret"

    private val refusal: ByteArray = ByteArray(Int.SIZE_BYTES)

    private val formats: Map<String, ByteArray> = mapOf(
        "org.nspasteboard.ConcealedType" to SECRET.encodeToByteArray(),
        "ExcludeClipboardContentFromMonitorProcessing" to refusal,
        "CanIncludeInClipboardHistory" to refusal,
        "CanUploadToCloudClipboard" to refusal,
        "x-kde-passwordManagerHint" to SECRET.encodeToByteArray(),
    )

    val marks: Map<DataFlavor, ByteArray> = formats.mapKeys { [native, _] -> flavorOf(native) }

    fun register() {
        formats.keys.forEach { native -> NativeFormats.register(flavor = flavorOf(native), native = native) }
    }

    private fun flavorOf(native: String): DataFlavor = Flavors.bytes("application/x-kiro-${native.lowercase()}")
}
