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

package com.davils.kiro.ui.web

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Globe
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.web.fixture.ValueSample
import com.davils.kiro.ui.web.view.WebViewStyles
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith

private val line = Border(width = 7.dp, color = Color.Red)

private val sample = WebViewStyles.Default.resolve(Theme.light()).let { style ->
    ValueSample(
        name = "WebViewStyle",
        values = listOf(
            style,
            style.copy(),
            style.copy(container = Color.Red),
            style.copy(shape = RectangleShape),
            style.copy(border = line),
            style.copy(border = null),
            style.copy(focusBorder = line),
            style.copy(progress = style.progress.copy(trackShape = CircleShape)),
            style.copy(failureIcon = Lucide.Globe),
        ),
    )
}

class ValueTypesTest : FunSpec({
    test("${sample.name} equals its copy and differs from every copy with a changed value") {
        sample.copy shouldBe sample.value
        sample.copy.hashCode() shouldBe sample.value.hashCode()
        sample.changed.forEach { changed -> changed shouldNotBe sample.value }
        sample.value shouldNotBe Any()
    }

    test("${sample.name} describes itself by its name and values") {
        sample.value.toString() shouldStartWith sample.name
        sample.changed.forEach { changed -> changed.toString() shouldStartWith sample.name }
    }
})
