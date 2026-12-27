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

package com.davils.kiro.ui.ai.inlinecitation

import com.davils.kiro.ui.ai.sources.addressTextOf

private const val DELIMITERS: String = "/\\?#"
private const val HOST_SIGNS: String = "-._"
private const val ADDRESS_SIGNS: String = ".:%"
private const val SLASHES: Int = 2

private val scheme: Regex = Regex("^([A-Za-z][A-Za-z0-9+.-]*):")
private val port: Regex = Regex("^[0-9]+([/\\\\?#]|$)")
private val webSchemes: Set<String> = setOf("http", "https", "ftp", "ws", "wss")

internal fun hostOf(address: String): String {
    val shown = addressTextOf(address)
    val name = schemeOf(shown) ?: return serverOf(shown)
    val rest = shown.drop(name.length + 1)
    val slashes = rest.takeWhile { char -> char == '/' || char == '\\' }.length
    val isReadable = isWeb(name) && slashes >= SLASHES
    val isBare = !isWeb(name) && port.containsMatchIn(rest)
    val server = serverOf(shown).takeIf { isBare } ?: serverOf(rest.drop(slashes)).takeIf { isReadable }
    return server.orEmpty()
}

internal fun isWebAddress(address: String): Boolean {
    val name = schemeOf(addressTextOf(address))
    return name != null && isWeb(name)
}

private fun schemeOf(shown: String): String? = scheme.find(shown)?.run { groupValues.last() }

private fun isWeb(name: String): Boolean = name.lowercase() in webSchemes

private fun serverOf(rest: String): String {
    val authority = rest.takeWhile { char -> char !in DELIMITERS }
    val server = authority.substringAfterLast(delimiter = '@')
    val isBracketed = server.startsWith('[')
    val bracketed = server.substringBefore(delimiter = ']').removePrefix(prefix = "[")
    val named = server.substringBefore(delimiter = ':').removePrefix(prefix = "www.")
    val host = bracketed.takeIf { isBracketed } ?: named
    val signs = ADDRESS_SIGNS.takeIf { isBracketed } ?: HOST_SIGNS
    return host.takeIf { name -> name.all { char -> char.isLetterOrDigit() || char in signs } }.orEmpty()
}
