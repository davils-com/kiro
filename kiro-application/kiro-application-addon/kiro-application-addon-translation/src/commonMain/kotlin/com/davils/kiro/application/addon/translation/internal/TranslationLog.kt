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

package com.davils.kiro.application.addon.translation.internal

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log

internal class TranslationLog(private val logger: Logger) {
    fun spoken(formats: Formats) {
        val _ = isolated {
            logger.log(LogLevel.Info) {
                field(name = "language", value = "${formats.language}")
                field(name = "region", value = formats.region.orEmpty())
                "The application speaks a language"
            }
        }
    }

    fun notOffered(wanted: LanguageTag) {
        val _ = isolated {
            logger.log(LogLevel.Warn) {
                field(name = "language", value = "$wanted")
                "The chosen language is not offered, so the closest one is spoken"
            }
        }
    }
}
