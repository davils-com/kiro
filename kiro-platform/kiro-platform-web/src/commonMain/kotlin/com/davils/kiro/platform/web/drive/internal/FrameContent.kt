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

package com.davils.kiro.platform.web.drive.internal

import kotlin.io.encoding.Base64

internal class FrameContent private constructor(val text: String, val hasBridge: Boolean) {
    companion object {
        private const val CHARSET: String = "charset="
        private val readable: Set<String> = setOf("application/json", "application/xml", "application/javascript")
        private val spelled: Set<String> = setOf("", "utf-8", "utf8", "us-ascii")
        private val signs: Map<String, String> = mapOf("&" to "&amp;", "<" to "&lt;", ">" to "&gt;")

        fun of(file: ServedFile, security: String, bridge: String): FrameContent? {
            val name = file.mediaType.substringBefore(';')
            val type = name.trim().lowercase()
            val start = """<meta http-equiv="Content-Security-Policy" content="$security">"""
            if (type.startsWith("image/")) return FrameContent(text = start + picture(file, type), hasBridge = false)
            return written(file = file, type = type, before = start, bridge = bridge)
        }

        private fun written(file: ServedFile, type: String, before: String, bridge: String): FrameContent? {
            val isPage = type == "text/html"
            val isText = type.startsWith("text/") || type in readable
            if (!isText || !isSpelled(file.mediaType)) return null
            val words = wordsOf(file)
            val content = "$bridge$words".takeIf { isPage } ?: masked(words)
            return FrameContent(text = before + content, hasBridge = isPage && bridge.isNotEmpty())
        }

        private fun wordsOf(file: ServedFile): String {
            val bytes = file.bytes.toByteArray()
            return bytes.decodeToString()
        }

        private fun picture(file: ServedFile, type: String): String {
            val kind = type.filter { sign -> sign.isLetterOrDigit() || sign in "/+-." }
            return """<img alt="" src="data:$kind;base64,${Base64.encode(file.bytes.toByteArray())}">"""
        }

        private fun masked(words: String): String {
            val masked = signs.entries.fold(words) { text, [sign, name] ->
                text.replace(oldValue = sign, newValue = name)
            }
            return "<pre>\n$masked</pre>"
        }

        private fun isSpelled(mediaType: String): Boolean {
            val type = mediaType.lowercase()
            val name = type.substringAfter(delimiter = CHARSET, missingDelimiterValue = "").substringBefore(';')
            return name.trim(' ', '"') in spelled
        }
    }
}
