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

package com.davils.kiro.platform.web.resource.internal

internal object MediaTypes {
    private const val UNKNOWN: String = "application/octet-stream"
    private const val WORDS: String = ";charset=utf-8"

    private val types: Map<String, String> = mapOf(
        "html" to "text/html$WORDS",
        "htm" to "text/html$WORDS",
        "css" to "text/css$WORDS",
        "js" to "text/javascript$WORDS",
        "mjs" to "text/javascript$WORDS",
        "json" to "application/json",
        "map" to "application/json",
        "txt" to "text/plain$WORDS",
        "xml" to "application/xml",
        "wasm" to "application/wasm",
        "svg" to "image/svg+xml",
        "png" to "image/png",
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "gif" to "image/gif",
        "webp" to "image/webp",
        "avif" to "image/avif",
        "ico" to "image/x-icon",
        "woff" to "font/woff",
        "woff2" to "font/woff2",
        "ttf" to "font/ttf",
        "otf" to "font/otf",
        "mp3" to "audio/mpeg",
        "wav" to "audio/wav",
        "ogg" to "audio/ogg",
        "mp4" to "video/mp4",
        "webm" to "video/webm",
        "pdf" to "application/pdf",
    )

    fun of(path: String): String {
        val name = path.substringAfterLast('/')
        val ending = name.substringAfterLast(delimiter = '.', missingDelimiterValue = "")
        return types[ending.lowercase()] ?: UNKNOWN
    }
}
