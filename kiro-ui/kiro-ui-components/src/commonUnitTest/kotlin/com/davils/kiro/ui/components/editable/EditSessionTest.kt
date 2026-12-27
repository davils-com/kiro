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

package com.davils.kiro.ui.components.editable

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val DRAFT: String = "Draft"
private const val FINAL: String = "Final"
private const val OTHER: String = "Other"

class EditSessionTest : FunSpec({
    test("starts from the value and hands back a changed draft that is kept") {
        val session = EditSession()

        session.begin(DRAFT)
        session.isEditing shouldBe true
        session.draft shouldBe DRAFT
        session.draft = FINAL

        session.finish(isKept = true, isReturning = true) shouldBe FINAL
        session.isEditing shouldBe false
        session.isReturning shouldBe true
    }

    test("hands back nothing for a draft that is dropped or was not changed") {
        val session = EditSession()

        session.begin(DRAFT)
        session.draft = OTHER
        session.finish(isKept = false, isReturning = false) shouldBe null
        session.isReturning shouldBe false

        session.begin(DRAFT)
        session.finish(isKept = true, isReturning = true) shouldBe null
    }

    test("ends only once and forgets that the focus returns") {
        val session = EditSession()

        session.finish(isKept = true, isReturning = true) shouldBe null
        session.isReturning shouldBe false

        session.begin(DRAFT)
        session.draft = FINAL
        session.finish(isKept = true, isReturning = true) shouldBe FINAL
        session.finish(isKept = true, isReturning = true) shouldBe null
        session.returned()
        session.isReturning shouldBe false
    }

    test("follows a new value and drops what was typed over the old one") {
        val session = EditSession()

        session.follow(FINAL)
        session.draft shouldBe ""
        session.begin(DRAFT)
        session.follow(FINAL)
        session.draft shouldBe FINAL
        session.draft = OTHER
        session.follow(FINAL)
        session.draft shouldBe OTHER
        session.follow(DRAFT)
        session.draft shouldBe DRAFT
        session.finish(isKept = true, isReturning = false) shouldBe null
    }
})
