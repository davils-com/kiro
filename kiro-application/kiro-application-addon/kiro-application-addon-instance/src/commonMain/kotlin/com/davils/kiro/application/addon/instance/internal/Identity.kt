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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kore.core.random.Entropy
import kotlinx.io.bytestring.decodeToString

private const val ID_BYTES: Int = 16

private const val ID_LENGTH: Int = 32

private const val NAME_ID_LENGTH: Int = 16

private const val MAX_HOST_LENGTH: Int = 16

private const val HEX_RADIX: Int = 16

private const val HEX_DIGITS: Int = 2

private const val BYTE_MASK: Int = 0xFF

private const val PREFIX: String = "kiro-"

private const val FALLBACK_HOST: String = "app"

private const val DASH: String = "-"

private const val DASH_CHARACTER: Char = '-'

private val ID: Regex = Regex("[0-9a-f]{$ID_LENGTH}")

private val UNSAFE: Regex = Regex("[^a-z0-9]+")

internal class Identity(private val installation: Installation) {
    private val place: Path get() = installation.places.identity

    suspend fun read(): String? {
        val read = installation.files.readBytes(path = place, length = ID_LENGTH.toLong() + 1)
        val text = (read as? FileResult.Success)?.run { value.decodeToString() }
        return text?.takeIf { found -> ID.matches(found) }
    }

    suspend fun ensure(entropy: Entropy): String? {
        val found = read()
        if (found != null) return found
        val made = entropy.nextBytes(ID_BYTES).joinToString(separator = "") { byte -> hexOf(byte) }
        val written = installation.files.writeText(path = place, text = made)
        return made.takeIf { _ -> written is FileResult.Success }
    }

    companion object {
        fun nameOf(host: String, id: String): String {
            val cut = safe(host).take(MAX_HOST_LENGTH)
            return "$PREFIX${cut.trim(DASH_CHARACTER)}-${id.take(NAME_ID_LENGTH)}"
        }

        fun electionOf(host: String): String = "$PREFIX${safe(host)}"

        private fun safe(host: String): String {
            val replaced = host.lowercase().replace(UNSAFE, DASH)
            return replaced.trim(DASH_CHARACTER).ifEmpty { FALLBACK_HOST }
        }

        private fun hexOf(byte: Byte): String =
            (byte.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(HEX_DIGITS, '0')
    }
}
