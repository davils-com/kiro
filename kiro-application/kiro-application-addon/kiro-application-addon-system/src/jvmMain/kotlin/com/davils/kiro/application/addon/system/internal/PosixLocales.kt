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

package com.davils.kiro.application.addon.system.internal

private val Unnamed: Set<String> = setOf("C", "POSIX")

internal object PosixLocales {
    fun readingOf(settings: List<String>): LocaleReading? {
        val named = settings.mapNotNull { setting ->
            val key = setting.substringBefore('=', missingDelimiterValue = "")
            key.takeIf(String::isNotEmpty)?.let { found -> found to setting.substringAfter('=') }
        }
        val values = named.toMap()
        val main = values["LANG"]?.let(::tagOf)
        val listed = values["LANGUAGE"].orEmpty().split(':')
        val wanted = listed.mapNotNull(::tagOf)
        val languages = wanted.ifEmpty { listOfNotNull(main) }
        val formats = values["LC_TIME"]?.let(::tagOf) ?: main
        val region = formats?.substringAfter('-', missingDelimiterValue = "")
        return LocaleReading(languages, region?.ifEmpty { null }).takeUnless { languages.isEmpty() && region == null }
    }

    fun tagOf(name: String): String? {
        val plain = name.substringBefore('.').substringBefore('@')
        if (plain.isEmpty() || plain in Unnamed) return null
        return plain.replace(oldChar = '_', newChar = '-')
    }
}
