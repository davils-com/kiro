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

private const val DELIMITERS: String = "/\\?#"

private val scheme: Regex = Regex("^[A-Za-z][A-Za-z0-9+.-]*:[/\\\\]{2}")

internal fun hostOf(address: String): String {
    val rest = scheme.replaceFirst(input = address.trim(), replacement = "")
    val authority = rest.takeWhile { char -> char !in DELIMITERS }
    val server = authority.substringAfterLast(delimiter = '@')
    val bracketed = server.substringBefore(delimiter = ']').removePrefix(prefix = "[")
    val named = server.substringBefore(delimiter = ':').removePrefix(prefix = "www.")
    return bracketed.takeIf { server.startsWith('[') } ?: named
}
