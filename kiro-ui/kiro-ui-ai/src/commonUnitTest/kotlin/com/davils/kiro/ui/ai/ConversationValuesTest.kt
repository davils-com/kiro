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

package com.davils.kiro.ui.ai

import com.davils.kiro.ui.ai.messagebranch.BranchTexts
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelResults
import com.davils.kiro.ui.ai.openinchat.OpenInChatTarget
import com.davils.kiro.ui.ai.promptinput.PromptAttachment
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptTexts
import com.davils.kiro.ui.ai.voiceselector.VoiceOption
import com.davils.kiro.ui.ai.voiceselector.VoicePreview
import com.davils.kiro.ui.ai.voiceselector.VoiceTexts
import com.davils.kiro.ui.components.attachment.AttachmentState
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val OTHER: String = "other"

private fun checkVariants(base: Any, variants: List<Any>) {
    (base == base) shouldBe true
    (base == OTHER) shouldBe false
    variants.forEach { variant -> variant shouldNotBe base }
}

class ConversationValuesTest : FunSpec({
    test("options and attachments differ in each of their values") {
        val model = ModelOption(id = "a", label = "A", group = "G", description = "D", keywords = listOf("k"))
        checkVariants(
            base = model,
            variants = listOf(
                model.copy(id = OTHER),
                model.copy(label = OTHER),
                model.copy(group = OTHER),
                model.copy(description = null),
                model.copy(keywords = emptyList()),
            ),
        )
        val voice = VoiceOption(id = "a", label = "A", group = "G", attributes = listOf("x"), description = "D")
        checkVariants(
            base = voice,
            variants = listOf(
                voice.copy(id = OTHER),
                voice.copy(label = OTHER),
                voice.copy(group = OTHER),
                voice.copy(attributes = emptyList()),
                voice.copy(description = null),
            ),
        )
        val attachment = PromptAttachment(id = "a", name = "a.txt", description = "D", icon = Lucide.FileText)
        checkVariants(
            base = attachment,
            variants = listOf(
                attachment.copy(id = OTHER),
                attachment.copy(name = OTHER),
                attachment.copy(description = null),
                attachment.copy(state = AttachmentState.Error),
                attachment.copy(icon = null),
            ),
        )
        attachment.copy(icon = null).toString() shouldBe
            "PromptAttachment(id=a, name=a.txt, description=D, state=Done, icon=null)"
        model.copy(description = null).hashCode() shouldBe model.copy(description = null).hashCode()
        voice.copy(description = null).toString() shouldBe
            "VoiceOption(id=a, label=A, group=G, attributes=[x], description=null)"
    }

    test("handlers, previews and targets differ in each of their values") {
        val stop = {}
        val handlers = PromptInputHandlers(onStop = stop, onAttach = stop, onPaste = stop)
        checkVariants(
            base = handlers,
            variants = listOf(
                handlers.copy(onStop = null),
                handlers.copy(onAttach = null),
                handlers.copy(onPaste = null),
                handlers.copy(onRemove = { _ -> }),
                handlers.copy(onRetry = stop),
            ),
        )
        PromptInputHandlers().hashCode() shouldBe PromptInputHandlers().hashCode()
        PromptInputHandlers().toString() shouldBe
            "PromptInputHandlers(onStop=null, onAttach=null, onPaste=null, dropTarget=Modifier, " +
            "onRemove=null, onRetry=null)"
        val preview = VoicePreview(onPreview = {}, playing = "a")
        checkVariants(base = preview, variants = listOf(preview.copy(onPreview = {}), preview.copy(playing = null)))
        preview.copy(playing = null).hashCode() shouldBe preview.copy(playing = null).hashCode()
        val target = OpenInChatTarget(label = "A", onOpen = {}, icon = Lucide.Copy)
        checkVariants(
            base = target,
            variants = listOf(target.copy(label = OTHER), target.copy(onOpen = {}), target.copy(icon = null)),
        )
        target.copy(icon = null).hashCode() shouldBe target.copy(icon = null).hashCode()
    }

    test("texts are equal for equal formats") {
        val formats = Theme.light().formats
        val texts = listOf(BranchTexts(formats), VoiceTexts(formats), PromptTexts(formats), ModelResults(formats))
        val again = listOf(BranchTexts(formats), VoiceTexts(formats), PromptTexts(formats), ModelResults(formats))

        texts shouldBe again
        texts.map { text -> text.hashCode() } shouldBe again.map { text -> text.hashCode() }
        texts.forEach { text -> (text == OTHER) shouldBe false }
        ModelResults(formats).toString() shouldBe "ModelResults"
    }
})
