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
import java.net.URI

private const val OS_NAME: String = "os.name"

private const val APPLE: String = "mac"

private const val APPLE_LINK: String = "public.url"

private const val LINE: String = "\r\n"

internal object LinkOffers {
    val appleLink: DataFlavor = Flavors.bytes("application/x-kiro-link")

    val javaLink: DataFlavor = DataFlavor("application/x-java-url;class=java.net.URL")

    fun of(links: List<String>, osName: String = System.getProperty(OS_NAME).orEmpty()): List<Offer> {
        val isApple = osName.startsWith(prefix = APPLE, ignoreCase = true)
        val write = ::appleOffersOf.takeIf { isApple } ?: ::commonOffersOf
        val offers = links.ifEmpty { null }?.let(write)
        return offers.orEmpty()
    }

    private fun commonOffersOf(links: List<String>): List<Offer> {
        val list = links.joinToString(separator = "") { link -> "$link$LINE" }
        return listOf(Flavors.links to { list }) + javaOffersOf(links.first())
    }

    private fun appleOffersOf(links: List<String>): List<Offer> {
        NativeFormats.register(flavor = appleLink, native = APPLE_LINK)
        return listOf(appleLink to { links.first().byteInputStream() })
    }

    private fun javaOffersOf(link: String): List<Offer> {
        val url = isolated { URI(link).toURL() }
        return listOfNotNull(url.getOrNull()).map { found -> javaLink to { found } }
    }
}
