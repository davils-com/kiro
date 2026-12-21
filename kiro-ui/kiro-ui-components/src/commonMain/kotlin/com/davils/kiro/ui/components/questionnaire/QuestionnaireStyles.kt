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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide

private const val HALF: Float = 0.5f
private const val CHECKED_BORDER: Float = 0.4f
private const val DARK_CHOICE: Float = 0.2f
private const val DARK_INDICATOR: Float = 0.3f

/**
 * Resolves the [QuestionnaireStyle] of a theme.
 *
 * The styles of a theme are found under [QuestionnaireStyleKey]. Override them in [Theme.components] to change every
 * questionnaire of the theme.
 *
 * @since 1.0.0
 */
public fun interface QuestionnaireStyles {
    /**
     * Returns the style of a questionnaire for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a questionnaire.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): QuestionnaireStyle

    /**
     * Holds the default [QuestionnaireStyles].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default questionnaire styles, which derive the style from the tokens of the theme alone.
         *
         * @since 1.0.0
         */
        public val Default: QuestionnaireStyles = QuestionnaireStyles(::defaultQuestionnaireStyle)
    }
}

/**
 * The key of the questionnaire styles in [Theme.components]. Its default is [QuestionnaireStyles.Default].
 *
 * @since 1.0.0
 */
public val QuestionnaireStyleKey: StyleKey<QuestionnaireStyles> = StyleKey(
    name = "questionnaire",
) { _ -> QuestionnaireStyles.Default }

/**
 * Returns the style of a questionnaire in the current theme: the [QuestionnaireStyles] under [QuestionnaireStyleKey],
 * changed by the overrides of [Theme.components]. It is the default style of [Questionnaire].
 *
 * @return the style of a questionnaire in the current theme.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun questionnaireStyle(): QuestionnaireStyle = QuestionnaireStyleKey.current.resolve(theme)

internal fun defaultQuestionnaireStyle(theme: Theme): QuestionnaireStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val sm = theme.textStyleOf(size = scale.sm)
    val progress = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium)
    return QuestionnaireStyle(
        gap = theme.spacing(steps = 4f),
        progressStyle = progress.copy(fontFeatureSettings = "tnum"),
        progressColor = colors.content.subtle,
        titleStyle = theme.textStyleOf(
            size = scale.base,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.snug,
            family = theme.typography.families.heading,
        ),
        titleSpacing = theme.spacing(steps = 4f),
        descriptionStyle = sm,
        descriptionColor = colors.content.subtle,
        choicesGap = theme.spacing(steps = 2f),
        choice = defaultChoiceStyle(theme),
        errorStyle = sm,
        errorColor = colors.status.critical.content,
        errorSpacing = theme.spacing(steps = 2f),
        actionsGap = theme.spacing(steps = 2f),
        actionsMinHeight = theme.sizes.md.height,
        labels = questionnaireLabelsOf(theme.formats),
    )
}

private fun defaultChoiceStyle(theme: Theme): QuestionnaireChoiceStyle {
    val colors = theme.colors
    val isDark = theme.isDark
    val typography = theme.typography
    return QuestionnaireChoiceStyle(
        minHeight = theme.spacing(steps = 11f),
        shape = RoundedCornerShape(theme.radii.lg),
        padding = PaddingValues(horizontal = theme.spacing(steps = 3f), vertical = theme.spacing(steps = 2.5f)),
        gap = theme.spacing(steps = 2.5f),
        container = theme.inputTint(DARK_CHOICE).takeIf { isDark } ?: Color.Transparent,
        hover = colors.fill.soft.copy(alpha = HALF),
        checkedContainer = colors.fill.soft,
        border = colors.stroke.field,
        checkedBorder = colors.accent.solid.copy(alpha = CHECKED_BORDER),
        invalidBorder = colors.status.critical.content,
        focusBorder = colors.stroke.focus,
        ring = theme.ringColor(),
        ringWidth = theme.focusRing.width,
        disabledAlpha = theme.disabledAlpha,
        labelStyle = theme.textStyleOf(size = typography.scale.sm, lineHeight = typography.leading.snug),
        labelGap = theme.spacing(steps = 0.5f),
        descriptionColor = colors.content.subtle,
        indicatorSize = theme.spacing(steps = 4f),
        indicatorShape = RoundedCornerShape(theme.spacing(steps = 1f)),
        radioShape = CircleShape,
        indicatorOffset = theme.spacing(steps = 0.45f),
        indicatorBorder = colors.stroke.field,
        indicatorContainer = theme.inputTint(DARK_INDICATOR).takeIf { isDark } ?: Color.Transparent,
        indicatorChecked = colors.accent.solid,
        indicatorContent = colors.accent.onSolid,
        dotSize = theme.spacing(steps = 2f),
        checkIcon = Lucide.Check,
        checkSize = theme.spacing(steps = 3.5f),
        shortcutSize = theme.spacing(steps = 5f),
        shortcutShape = RoundedCornerShape(theme.radii.md),
        shortcutBorder = colors.stroke.field,
        shortcutContainer = colors.surface.canvas,
        shortcutStyle = theme.textStyleOf(
            size = typography.scale.xs,
            weight = FontWeight.Medium,
            lineHeight = typography.leading.none,
            family = typography.families.mono,
        ),
        shortcutColor = colors.content.subtle,
    )
}
