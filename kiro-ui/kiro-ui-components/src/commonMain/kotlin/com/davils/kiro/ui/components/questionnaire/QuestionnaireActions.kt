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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.primitive.interaction.submitKeys
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.KeyPress
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText

/**
 * Shows a text field for the answer to the current question of a [Questionnaire], which takes the kind
 * [QuestionKind.Text].
 *
 * The typed text is stored as an [Answer.Text]. Pressing Enter moves to the next question, or submits the questionnaire
 * on the last one. The field is marked invalid while the current question is missing its answer.
 *
 * @param modifier the modifier of the field, which fills the available width.
 * @param placeholder the text shown while the field is empty, or `null` for none.
 * @param enabled whether the field can be edited.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun QuestionnaireInput(modifier: Modifier = Modifier, placeholder: String? = null, enabled: Boolean = true) {
    val context = questionnaire()
    val state = context.state
    val key = state.current.key
    val text = (state.answerOf(key) as? Answer.Text)?.text.orEmpty()
    val press = remember { KeyPress() }
    val submit = Modifier
        .onFocusChanged { focus -> press.follow(focus.hasFocus) }
        .onPreviewKeyEvent { event ->
            val isEnter = event.key in submitKeys
            val question = ItemKey(value = key, occurrence = 0)
            if (isEnter && event.type == KeyEventType.KeyDown) press.press(key = event.key, target = question)
            val isReleased = isEnter && event.type == KeyEventType.KeyUp && press.release(event.key) == question
            if (isReleased) context.advance(QuestionnaireState::next)
            isEnter
        }
    Input(
        value = text,
        onValueChange = { typed -> state.answer(key, Answer.Text(typed)) },
        modifier = modifier.fillMaxWidth().then(submit),
        placeholder = placeholder,
        enabled = enabled,
        isInvalid = state.invalid == key,
    )
}

/**
 * Places the buttons of a [Questionnaire] in a row, such as [QuestionnairePrevious], [QuestionnaireSkip],
 * [QuestionnaireNext] and [QuestionnaireSubmit].
 *
 * @param modifier the modifier of the row, which fills the available width.
 * @param content the buttons.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun QuestionnaireActions(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val style = questionnaire().style
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = style.actionsMinHeight.scaledWithText()),
        horizontalArrangement = Arrangement.spacedBy(style.actionsGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Shows a button that moves back to the previous question of a [Questionnaire].
 *
 * It takes the remaining width of the row and places the button at its start, so that the buttons after it sit at the
 * end. On the first question the button is hidden while the space stays.
 *
 * @param modifier the modifier of the button.
 * @param text the text of the button; its default comes from the labels of the theme's questionnaire style.
 * @param variant the variant of the button.
 * @param size the size of the button.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun RowScope.QuestionnairePrevious(
    modifier: Modifier = Modifier,
    text: String = questionnaireStyle().labels.previous,
    variant: ButtonVariant = ButtonVariant.Outline,
    size: ButtonSize = ButtonSize.Default,
) {
    val context = questionnaire()
    Box(modifier = Modifier.weight(1f)) {
        if (!context.state.isFirst) {
            Button(
                onClick = { context.state.previous() },
                modifier = modifier,
                variant = variant,
                size = size,
            ) { Text(text) }
        }
    }
}

/**
 * Shows a button that skips the current question of a [Questionnaire] with an [Answer.Skipped] and moves to the next
 * one, or submits the questionnaire on the last one. It is not shown for a required question.
 *
 * @param modifier the modifier of the button.
 * @param text the text of the button; its default comes from the labels of the theme's questionnaire style.
 * @param variant the variant of the button.
 * @param size the size of the button.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun QuestionnaireSkip(
    modifier: Modifier = Modifier,
    text: String = questionnaireStyle().labels.skip,
    variant: ButtonVariant = ButtonVariant.Outline,
    size: ButtonSize = ButtonSize.Default,
) {
    val context = questionnaire()
    if (context.state.current.isRequired) return
    Button(
        onClick = { context.advance(QuestionnaireState::skip) },
        modifier = modifier,
        variant = variant,
        size = size,
    ) { Text(text) }
}

/**
 * Shows a button that moves to the next question of a [Questionnaire], unless the current question is required and
 * missing its answer. It is not shown on the last question.
 *
 * @param modifier the modifier of the button.
 * @param text the text of the button; its default comes from the labels of the theme's questionnaire style.
 * @param variant the variant of the button.
 * @param size the size of the button.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun QuestionnaireNext(
    modifier: Modifier = Modifier,
    text: String = questionnaireStyle().labels.next,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
) {
    val context = questionnaire()
    if (context.state.isLast) return
    Button(
        onClick = { context.advance(QuestionnaireState::next) },
        modifier = modifier,
        variant = variant,
        size = size,
    ) { Text(text) }
}

/**
 * Shows a button that submits a [Questionnaire] and hands its answers to its `onSubmit`, or moves to the first required
 * question that is missing its answer. It is only shown on the last question, and disabled once the questionnaire is
 * submitted, until an answer changes or [QuestionnaireState.reopen] is called.
 *
 * @param modifier the modifier of the button.
 * @param text the text of the button; its default comes from the labels of the theme's questionnaire style.
 * @param variant the variant of the button.
 * @param size the size of the button.
 * @throws IllegalArgumentException if it is not placed inside a [Questionnaire].
 * @since 1.0.0
 */
@Composable
public fun QuestionnaireSubmit(
    modifier: Modifier = Modifier,
    text: String = questionnaireStyle().labels.submit,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
) {
    val context = questionnaire()
    if (!context.state.isLast) return
    Button(
        onClick = { context.advance(QuestionnaireState::submit) },
        modifier = modifier,
        enabled = !context.state.isSubmitted,
        variant = variant,
        size = size,
    ) { Text(text) }
}
