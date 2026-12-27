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

package com.davils.kiro.ui.diagram.drawing

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.diagram.drawing.internal.MeasuredWords
import com.davils.kiro.ui.diagram.picture.internal.WordKind
import com.davils.kiro.ui.diagram.picture.internal.Words
import com.davils.kiro.ui.diagram.view.DiagramStyles
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.floats.shouldBeGreaterThan
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.measureTime

private const val WIDTH: Int = 200
private const val SHORT: Int = 10_000
private const val TIMES: Int = 4
private const val ROOM: Int = 2
private const val PAUSE: Int = 200

private fun words(): MeasuredWords {
    val measurer = TextMeasurer(
        defaultFontFamilyResolver = createFontFamilyResolver(),
        defaultLocaleList = LocaleList("en-US"),
        defaultDensity = Density(density = 1f),
        defaultLayoutDirection = LayoutDirection.Ltr,
    )
    return MeasuredWords(measurer = measurer, style = DiagramStyles.Default.resolve(Theme.light()), width = WIDTH)
}

private fun timeOf(length: Int): Duration {
    val name = Words(text = "\u1100".repeat(length), kind = WordKind.Node)
    return measureTime { words().sizeOf(name).height shouldBeGreaterThan 0f }
}

class MeasuredWordsTest : FunSpec({
    test("the time a name takes grows with its length and no faster") {
        val _ = timeOf(SHORT)
        val short = timeOf(SHORT)

        timeOf(SHORT * TIMES) shouldBeLessThan short * TIMES * ROOM + PAUSE.milliseconds
    }

    test("a long name is as high as its lines") {
        val words = words()
        val one = words.sizeOf(Words(text = "word", kind = WordKind.Node))
        val many = words.sizeOf(Words(text = "word\n".repeat(SHORT).trim(), kind = WordKind.Node))

        many.height shouldBeGreaterThan one.height * (SHORT - 1)
    }
})
