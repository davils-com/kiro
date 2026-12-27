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

package com.davils.kiro.ui.ai.promptinput

import com.davils.kiro.ui.components.attachment.AttachmentState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

private const val REPORT_FILE: String = "report.pdf"
private const val REPORT: String = "report"

class PromptInputStateTest : FunSpec({
    test("adds attachments, replaces one with the same id and removes one by its id") {
        val state = PromptInputState()
        val uploading = PromptAttachment(id = REPORT, name = REPORT_FILE, state = AttachmentState.Uploading)
        val done = uploading.copy(state = AttachmentState.Done, description = "2 MB")

        state.isEmpty shouldBe true
        state.attach(uploading)
        state.attach(PromptAttachment(id = "chart", name = "chart.png"))
        state.attach(done)
        val states = state.attachments.map { attachment -> attachment.state }
        states shouldBe listOf(AttachmentState.Done, AttachmentState.Done)
        state.attachments.first() shouldBe done
        state.isEmpty shouldBe false
        state.remove(id = REPORT)
        state.attachments.map { attachment -> attachment.id } shouldBe listOf("chart")
    }

    test("changes an attachment only while it is there, not after it was removed or sent") {
        val state = PromptInputState()
        val uploading = PromptAttachment(id = REPORT, name = REPORT_FILE, state = AttachmentState.Uploading)
        val done = uploading.copy(state = AttachmentState.Done)

        state.attach(uploading)
        state.update(done)
        state.attachments shouldBe listOf(done)
        state.remove(id = REPORT)
        state.update(done)
        state.attach(uploading)
        state.clear()
        state.update(done)
        state.attachments shouldBe emptyList()
    }

    test("counts a text as something to send unless it is blank and clears everything") {
        val state = PromptInputState(text = "  ")

        state.isEmpty shouldBe true
        state.text = "Check the disks"
        state.isEmpty shouldBe false
        state.attach(PromptAttachment(id = REPORT, name = REPORT_FILE))
        state.toString() shouldStartWith "PromptInputState("
        state.clear()
        state.text shouldBe ""
        state.attachments shouldBe emptyList()
    }
})
