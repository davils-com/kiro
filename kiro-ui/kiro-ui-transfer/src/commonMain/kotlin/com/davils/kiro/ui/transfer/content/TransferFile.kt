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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize

/**
 * A file that a person handed the application through the clipboard or by dropping it, or that the application hands
 * out.
 *
 * Its name comes from outside: it is neither a safe path nor a proof of what the file holds.
 *
 * @since 1.0.0
 */
public interface TransferFile {
    /**
     * The name of the file, without the directory it lies in.
     *
     * @since 1.0.0
     */
    public val name: String

    /**
     * The size of the file now, or `null` when it is unknown, as for a directory.
     *
     * @since 1.0.0
     */
    public val size: DataSize?

    /**
     * Reads the whole file, unless it is larger than [limit].
     *
     * @param limit the most the file may hold; it also ends the reading of a file that grows meanwhile.
     * @return what the file holds, or why it was not read.
     * @since 1.0.0
     */
    public suspend fun readBytes(limit: DataSize): Outcome<ByteArray, TransferRefusal>
}

/**
 * What follows the last dot of the name of the file in lower case, or an empty text without one.
 *
 * @since 1.0.0
 */
public val TransferFile.extension: String
    get() {
        val ending = name.substringAfterLast(delimiter = '.', missingDelimiterValue = "")
        return ending.lowercase()
    }
