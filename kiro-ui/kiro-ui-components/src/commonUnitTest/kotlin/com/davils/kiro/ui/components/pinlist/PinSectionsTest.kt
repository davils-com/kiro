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

package com.davils.kiro.ui.components.pinlist

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INBOX: String = "inbox"
private const val DRAFTS: String = "drafts"
private const val SENT: String = "sent"
private const val ARCHIVE: String = "archive"

class PinSectionsTest : FunSpec({
    val values = listOf(INBOX, DRAFTS, SENT, ARCHIVE)

    test("puts the pinned rows first and keeps the declared order in both sections") {
        val sections = PinSections(values = values) { value -> value in setOf(SENT, INBOX) }

        sections.pinned shouldBe listOf(INBOX, SENT)
        sections.others shouldBe listOf(DRAFTS, ARCHIVE)
        sections.ordered shouldBe listOf(INBOX, SENT, DRAFTS, ARCHIVE)
        sections.isSplit shouldBe true
    }

    test("is one section while nothing or everything is pinned") {
        PinSections(values = values) { false }.isSplit shouldBe false
        PinSections(values = values) { true }.isSplit shouldBe false
        PinSections(values = values) { false }.ordered shouldBe values
    }
})
