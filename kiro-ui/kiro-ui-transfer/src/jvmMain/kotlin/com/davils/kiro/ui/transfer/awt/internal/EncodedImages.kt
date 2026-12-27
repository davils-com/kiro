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

import com.davils.kore.core.failure.isolated
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable

internal object EncodedImages {
    private const val IMAGE: String = "image"

    private val natives: Map<DataFlavor, String> = mapOf(
        Flavors.bytes("image/png") to "PNG",
        Flavors.bytes("image/tiff") to "TIFF",
        Flavors.bytes("image/jpeg") to "JFIF",
    )

    private val isRegistered: Boolean by lazy {
        natives.forEach { [flavor, native] -> NativeFormats.addReadable(flavor = flavor, native = native) }
        true
    }

    fun register(): Boolean = isRegistered

    fun offeredBy(transferable: Transferable): List<DataFlavor> {
        val offered = isolated { transferable.transferDataFlavors.filter(::isFile) }
        val files = offered.getOrDefault(emptyList())
        val known = natives.keys.filter { flavor -> flavor in files }
        return known + files.filterNot { flavor -> flavor in known }
    }

    private fun isFile(flavor: DataFlavor): Boolean =
        flavor.primaryType == IMAGE && flavor.isRepresentationClassInputStream
}
