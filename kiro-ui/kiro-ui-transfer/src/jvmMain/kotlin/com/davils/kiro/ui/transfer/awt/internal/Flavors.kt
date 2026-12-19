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

private const val LOCAL: String = DataFlavor.javaJVMLocalObjectMimeType

internal object Flavors {
    const val COPIED_FILES: String = "x-special/gnome-copied-files"

    val local: DataFlavor = DataFlavor("$LOCAL;class=${LocalContent::class.java.name}", null, loader())

    val links: DataFlavor = DataFlavor("text/uri-list;class=java.lang.String", null, loader())

    val copiedFiles: DataFlavor = bytes(COPIED_FILES)

    val html: List<DataFlavor> =
        listOf(DataFlavor.fragmentHtmlFlavor, DataFlavor.selectionHtmlFlavor, DataFlavor.allHtmlFlavor)

    fun bytes(mimeType: String): DataFlavor = DataFlavor("$mimeType;class=java.io.InputStream", null, loader())

    private fun loader(): ClassLoader? = Flavors::class.java.classLoader
}
