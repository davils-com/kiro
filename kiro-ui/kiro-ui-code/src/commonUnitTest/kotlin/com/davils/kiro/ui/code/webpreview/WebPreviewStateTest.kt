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

package com.davils.kiro.ui.code.webpreview

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "https://example.com"
private const val DOCS: String = "https://example.com/docs"
private const val BLOG: String = "https://example.com/blog"

class WebPreviewStateTest : FunSpec({
    test("starts at its first address without a history") {
        val state = WebPreviewState(initialUrl = HOME)

        state.url shouldBe HOME
        state.address shouldBe HOME
        state.hasPrevious shouldBe false
        state.hasNext shouldBe false
        WebPreviewState().url shouldBe ""
    }

    test("goes back and forward through the addresses it showed") {
        val state = WebPreviewState(initialUrl = HOME)

        state.navigate("  $DOCS ")
        state.url shouldBe DOCS
        state.back()
        state.url shouldBe HOME
        state.address shouldBe HOME
        state.hasNext shouldBe true
        state.back()
        state.url shouldBe HOME
        state.forward()
        state.url shouldBe DOCS
        state.forward()
        state.toString() shouldBe "WebPreviewState(url=$DOCS, hasPrevious=true, hasNext=false)"
    }

    test("forgets the addresses ahead when it goes somewhere new") {
        val state = WebPreviewState(initialUrl = HOME)

        state.navigate(DOCS)
        state.back()
        state.navigate(BLOG)
        state.hasNext shouldBe false
        state.back()
        state.url shouldBe HOME
    }

    test("reloads the address shown instead of adding it again and ignores a blank one") {
        val state = WebPreviewState(initialUrl = HOME)

        state.address = "typed"
        state.navigate(" ")
        state.address shouldBe HOME
        state.navigate(HOME)
        state.reloads shouldBe 1
        state.hasPrevious shouldBe false
        state.reload()
        state.reloads shouldBe 2
    }
})
