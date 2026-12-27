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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.code.testresults

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.disclosure.rememberDisclosureKeys
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.durationTextOf
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleMinus
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

/**
 * A card for the results of a test run: a summary with the counts of the tests that passed, failed and were skipped,
 * the duration of the run and a flat bar of their shares, and the suites in rows that show and hide their tests.
 *
 * The card shows what it is given and runs nothing. Each suite and each test has an icon of its outcome, named for a
 * screen reader; a test that failed shows its message and its stack trace below its name.
 *
 * @param suites the suites, in the order in which they are listed.
 * @param modifier the modifier of the card.
 * @param duration how long the whole run took, or `null` to leave it out.
 * @param keys which suites show their tests, by their names; remembered, with the suites that have a failed test
 * opened at first.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun TestResults(
    suites: List<TestSuite>,
    modifier: Modifier = Modifier,
    duration: Duration? = null,
    keys: DisclosureKeys = rememberDisclosureKeys(initial = failingSuitesOf(suites)),
    style: TestResultsStyle = testResultsStyle(),
) {
    val tally by remember(suites) { derivedStateOf { TestTally.of(suites.flatMap(TestSuite::tests)) } }
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Summary(tally = tally, duration = duration, style = style)
        Bar(tally = tally, style = style)
        if (suites.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                suites.forEach { suite -> Suite(suite = suite, keys = keys, style = style) }
            }
        }
    }
}

@Composable
private fun Summary(tally: TestTally, duration: Duration?, style: TestResultsStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = style.passedLabel(tally.passed), style = style.summaryStyle, color = style.passedColor)
        Text(text = style.failedLabel(tally.failed), style = style.summaryStyle, color = style.failedColor)
        Text(text = style.skippedLabel(tally.skipped), style = style.summaryStyle, color = style.skippedColor)
        Spacer(modifier = Modifier.weight(1f))
        duration?.let { time ->
            Text(text = style.duration(time), style = style.durationStyle, color = style.durationColor)
        }
    }
}

@Composable
private fun Bar(tally: TestTally, style: TestResultsStyle) {
    val shares = Modifier.drawBehind {
        drawRect(color = style.barTrack)
        val passed = tally.share(tally.passed) * size.width
        val failed = tally.share(tally.failed) * size.width
        val skipped = tally.share(tally.skipped) * size.width
        share(color = style.barPassed, start = 0f, width = passed)
        share(color = style.barFailed, start = passed, width = failed)
        share(color = style.barSkipped, start = passed + failed, width = skipped)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.barHeight)
            .clearAndSetSemantics {}
            .mirroredInRtl()
            .clip(style.barShape)
            .then(shares),
    )
}

private fun DrawScope.share(color: Color, start: Float, width: Float) {
    if (width <= 0f) return
    drawRect(color = color, topLeft = Offset(x = start, y = 0f), size = Size(width = width, height = size.height))
}

@Composable
private fun Suite(suite: TestSuite, keys: DisclosureKeys, style: TestResultsStyle) {
    val tally by remember(suite) { derivedStateOf { TestTally.of(suite.tests) } }
    val isExpanded = keys.isExpanded(suite.name)
    Column(modifier = Modifier.fillMaxWidth()) {
        DisclosureRow(
            isExpanded = isExpanded,
            onToggle = { keys.toggle(suite.name) },
            style = style.disclosure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            StatusIcon(status = tally.status, style = style)
            Text(text = suite.name, modifier = Modifier.weight(1f), style = style.suiteStyle, color = style.suiteColor)
            Text(text = style.suiteCount(tally.passed, tally.total), style = style.countStyle, color = style.countColor)
            suite.duration?.let { time ->
                Text(text = style.duration(time), style = style.durationStyle, color = style.durationColor)
            }
        }
        DisclosureContent(isExpanded = isExpanded, style = style.disclosure) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = style.testIndent, top = style.testGap),
                verticalArrangement = Arrangement.spacedBy(style.testGap),
            ) {
                suite.tests.forEach { test -> Test(test = test, style = style) }
            }
        }
    }
}

@Composable
private fun Test(test: TestCase, style: TestResultsStyle) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(style.testGap)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(style.testGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusIcon(status = test.status, style = style)
            Text(text = test.name, modifier = Modifier.weight(1f), style = style.testStyle, color = style.testColor)
            test.duration?.let { time ->
                Text(text = style.duration(time), style = style.durationStyle, color = style.durationColor)
            }
        }
        test.message?.let { message ->
            LongText(
                text = message,
                modifier = Modifier.padding(start = style.failureIndent),
                style = style.messageStyle,
                color = style.messageColor,
            )
        }
        test.stackTrace?.let { trace ->
            LongText(
                text = trace,
                modifier = Modifier.padding(start = style.failureIndent),
                style = style.stackStyle,
                color = style.stackColor,
            )
        }
    }
}

@Composable
private fun StatusIcon(status: TestStatus, style: TestResultsStyle) {
    val (icon, label, color) = when (status) {
        TestStatus.Passed -> Triple(style.passedIcon, style.passedStatus, style.passedColor)
        TestStatus.Failed -> Triple(style.failedIcon, style.failedStatus, style.failedColor)
        TestStatus.Skipped -> Triple(style.skippedIcon, style.skippedStatus, style.skippedColor)
    }
    Icon(
        icon = icon,
        contentDescription = label,
        style = IconStyle(size = style.iconSize.scaledWithText(), color = color),
    )
}

internal fun defaultTestResultsStyle(theme: Theme): TestResultsStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.testResults
    val formats = theme.formats
    return TestResultsStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        summaryStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        passedLabel = { count -> texts.passed(count = count.toLong()).text(formats) },
        failedLabel = { count -> texts.failed(count = count.toLong()).text(formats) },
        skippedLabel = { count -> texts.skipped(count = count.toLong()).text(formats) },
        passedColor = colors.status.success.content,
        failedColor = colors.status.critical.content,
        skippedColor = colors.content.subtle,
        durationStyle = theme.codeStyleOf(size = scale.xs),
        durationColor = colors.content.subtle,
        duration = { time -> durationTextOf(duration = time, formats = formats) },
        barHeight = theme.spacing(steps = 1.5f),
        barShape = RoundedCornerShape(theme.radii.sm),
        barTrack = colors.fill.soft,
        barPassed = colors.status.success.solid,
        barFailed = colors.status.critical.solid,
        barSkipped = colors.content.subtle,
        disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme),
        suiteStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        suiteColor = colors.content.strong,
        suiteCount = { passed, total ->
            texts.suite(passed = passed.toLong(), total = total.toLong()).text(formats)
        },
        countStyle = theme.textStyleOf(size = scale.xs),
        countColor = colors.content.subtle,
        iconSize = theme.sizes.sm.icon,
        passedIcon = Lucide.CircleCheck,
        failedIcon = Lucide.CircleX,
        skippedIcon = Lucide.CircleMinus,
        passedStatus = texts.passedStatus.text(formats),
        failedStatus = texts.failedStatus.text(formats),
        skippedStatus = texts.skippedStatus.text(formats),
        testStyle = theme.codeStyleOf(size = scale.xs),
        testColor = colors.content.default,
        testGap = theme.spacing(steps = 2f),
        testIndent = theme.spacing(steps = 1.5f),
        messageStyle = theme.textStyleOf(size = scale.xs),
        messageColor = colors.status.critical.content,
        stackStyle = theme.codeStyleOf(size = scale.xs),
        stackColor = colors.content.subtle,
        failureIndent = theme.sizes.sm.icon + theme.spacing(steps = 2f),
    )
}
