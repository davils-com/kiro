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

package com.davils.kiro.ui.components.questionnaire

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal fun questionnaireLabelsOf(formats: Formats): QuestionnaireLabels {
    val texts = ComponentTexts.questionnaire
    return QuestionnaireLabels(
        previous = texts.previous.text(formats),
        skip = texts.skip.text(formats),
        next = texts.next.text(formats),
        submit = texts.submit.text(formats),
        required = texts.required.text(formats),
        progress = ProgressText(formats)::of,
    )
}
