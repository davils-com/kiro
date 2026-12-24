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

package com.davils.kiro.platform.video.caption.internal

import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.CaptionPlace

internal object CaptionSettings {
    private const val PERCENT: Float = 100f
    private const val TOP_ROW: Int = 7
    private const val ROW: Int = 3
    private const val MIDDLE: Float = 0.45f
    private const val LINES: Float = 15f
    private const val OVERRIDE: String = "{\\an"

    private val aligns: Map<String, CaptionAlign> = mapOf(
        "start" to CaptionAlign.Start,
        "left" to CaptionAlign.Start,
        "center" to CaptionAlign.Center,
        "middle" to CaptionAlign.Center,
        "end" to CaptionAlign.End,
        "right" to CaptionAlign.End,
    )

    fun of(settings: String, content: String): Pair<CaptionPlace, String> {
        val key = content.takeIf { text -> text.startsWith(OVERRIDE) }?.getOrNull(OVERRIDE.length)
        val digit = key?.digitToIntOrNull()?.takeIf { found -> found > 0 }
        if (digit != null) return numbered(digit) to content.substringAfter('}')
        return placeOf(settings) to content
    }

    private fun numbered(digit: Int): CaptionPlace {
        val align = CaptionAlign.entries[(digit - 1) % ROW]
        val top = 0f.takeIf { digit >= TOP_ROW } ?: MIDDLE.takeIf { digit > ROW }
        return CaptionPlace(top = top, align = align)
    }

    private fun placeOf(settings: String): CaptionPlace {
        val pairs = settings.split(' ', '\t').filter { word -> ':' in word }
        val values = pairs.associate { word ->
            val value = word.substringAfter(':')
            word.substringBefore(':') to value.substringBefore(',')
        }
        return CaptionPlace(
            top = values["line"]?.let(::lineOf),
            start = values["position"]?.let(::percentOf),
            align = aligns[values["align"]] ?: CaptionAlign.Center,
        )
    }

    private fun lineOf(text: String): Float? {
        val line = text.toIntOrNull()?.takeIf { number -> number >= 0 }
        val top = line?.div(LINES)
        return percentOf(text) ?: top?.coerceAtMost(1f)
    }

    private fun percentOf(text: String): Float? {
        val number = text.removeSuffix("%").toFloatOrNull()
        val fraction = number?.div(PERCENT)
        return fraction?.takeIf { text.endsWith('%') && fraction in 0f..1f }
    }
}
