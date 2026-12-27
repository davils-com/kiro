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
import java.awt.datatransfer.SystemFlavorMap

internal object NativeFormats {
    fun register(flavor: DataFlavor, native: String) {
        val system = SystemFlavorMap.getDefaultFlavorMap() as? SystemFlavorMap
        system?.setNativesForFlavor(flavor, arrayOf(native))
    }

    fun addReadable(flavor: DataFlavor, native: String) {
        val system = SystemFlavorMap.getDefaultFlavorMap() as? SystemFlavorMap
        system?.addFlavorForUnencodedNative(native, flavor)
    }

    fun registerReadable(flavor: DataFlavor, native: String) {
        register(flavor = flavor, native = native)
        val system = SystemFlavorMap.getDefaultFlavorMap() as? SystemFlavorMap
        system?.setFlavorsForNative(native, arrayOf(flavor))
    }
}
