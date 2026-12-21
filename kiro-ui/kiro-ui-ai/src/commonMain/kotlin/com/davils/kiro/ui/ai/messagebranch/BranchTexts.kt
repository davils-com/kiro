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

package com.davils.kiro.ui.ai.messagebranch

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.ai.texts.AiTexts

internal class BranchTexts(private val formats: Formats) {
    fun position(current: Int, total: Int): String =
        AiTexts.messageBranch.position(current = current.toLong(), total = total.toLong()).text(formats)

    fun spoken(current: Int, total: Int): String =
        AiTexts.messageBranch.spoken(current = current.toLong(), total = total.toLong()).text(formats)

    override fun equals(other: Any?): Boolean = other is BranchTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
