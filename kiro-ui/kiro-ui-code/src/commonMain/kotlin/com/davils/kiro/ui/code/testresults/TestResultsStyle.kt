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

package com.davils.kiro.ui.code.testresults

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look and the texts of [TestResults].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property summaryStyle the text style of the counts in the summary.
 * @property passedLabel writes the count of the tests that passed.
 * @property failedLabel writes the count of the tests that failed.
 * @property skippedLabel writes the count of the tests that were skipped.
 * @property passedColor the color of the count and the icon of tests that passed.
 * @property failedColor the color of the count and the icon of tests that failed.
 * @property skippedColor the color of the count and the icon of tests that were skipped.
 * @property durationStyle the text style of a duration.
 * @property durationColor the color of a duration.
 * @property duration writes a duration.
 * @property barHeight the height of the bar that shows the share of each outcome.
 * @property barShape the shape of the bar.
 * @property barTrack the color of the bar where there are no tests.
 * @property barPassed the color of the share of the tests that passed.
 * @property barFailed the color of the share of the tests that failed.
 * @property barSkipped the color of the share of the tests that were skipped.
 * @property disclosure the look of the rows that show and hide the tests of a suite.
 * @property suiteStyle the text style of the name of a suite.
 * @property suiteColor the color of the name of a suite.
 * @property suiteCount writes how many tests of a suite passed.
 * @property countStyle the text style of the count of a suite.
 * @property countColor the color of the count of a suite.
 * @property iconSize the size of the icon of an outcome.
 * @property passedIcon the icon of a test or a suite that passed.
 * @property failedIcon the icon of a test or a suite that failed.
 * @property skippedIcon the icon of a test or a suite that was skipped.
 * @property passedStatus the spoken label of the icon of a test or a suite that passed.
 * @property failedStatus the spoken label of the icon of a test or a suite that failed.
 * @property skippedStatus the spoken label of the icon of a test or a suite that was skipped.
 * @property testStyle the text style of the name of a test.
 * @property testColor the color of the name of a test.
 * @property testGap the space between the parts of a test and between two tests.
 * @property testIndent the space before the tests, which sets them in below their suite.
 * @property messageStyle the text style of the message of a failure.
 * @property messageColor the color of the message of a failure.
 * @property stackStyle the text style of the stack trace of a failure.
 * @property stackColor the color of the stack trace of a failure.
 * @property failureIndent the space before the message and the stack trace of a failure, which sets them in below the
 * name of their test.
 * @since 1.0.0
 */
@Immutable
public class TestResultsStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val summaryStyle: TextStyle,
    public val passedLabel: (count: Int) -> String,
    public val failedLabel: (count: Int) -> String,
    public val skippedLabel: (count: Int) -> String,
    public val passedColor: Color,
    public val failedColor: Color,
    public val skippedColor: Color,
    public val durationStyle: TextStyle,
    public val durationColor: Color,
    public val duration: (duration: Duration) -> String,
    public val barHeight: Dp,
    public val barShape: Shape,
    public val barTrack: Color,
    public val barPassed: Color,
    public val barFailed: Color,
    public val barSkipped: Color,
    public val disclosure: DisclosureStyle,
    public val suiteStyle: TextStyle,
    public val suiteColor: Color,
    public val suiteCount: (passed: Int, total: Int) -> String,
    public val countStyle: TextStyle,
    public val countColor: Color,
    public val iconSize: Dp,
    public val passedIcon: IconGraphic,
    public val failedIcon: IconGraphic,
    public val skippedIcon: IconGraphic,
    public val passedStatus: String,
    public val failedStatus: String,
    public val skippedStatus: String,
    public val testStyle: TextStyle,
    public val testColor: Color,
    public val testGap: Dp,
    public val testIndent: Dp,
    public val messageStyle: TextStyle,
    public val messageColor: Color,
    public val stackStyle: TextStyle,
    public val stackColor: Color,
    public val failureIndent: Dp,
) {
    /**
     * Returns a copy of this [TestResultsStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        summaryStyle: TextStyle = this.summaryStyle,
        passedLabel: (count: Int) -> String = this.passedLabel,
        failedLabel: (count: Int) -> String = this.failedLabel,
        skippedLabel: (count: Int) -> String = this.skippedLabel,
        passedColor: Color = this.passedColor,
        failedColor: Color = this.failedColor,
        skippedColor: Color = this.skippedColor,
        durationStyle: TextStyle = this.durationStyle,
        durationColor: Color = this.durationColor,
        duration: (duration: Duration) -> String = this.duration,
        barHeight: Dp = this.barHeight,
        barShape: Shape = this.barShape,
        barTrack: Color = this.barTrack,
        barPassed: Color = this.barPassed,
        barFailed: Color = this.barFailed,
        barSkipped: Color = this.barSkipped,
        disclosure: DisclosureStyle = this.disclosure,
        suiteStyle: TextStyle = this.suiteStyle,
        suiteColor: Color = this.suiteColor,
        suiteCount: (passed: Int, total: Int) -> String = this.suiteCount,
        countStyle: TextStyle = this.countStyle,
        countColor: Color = this.countColor,
        iconSize: Dp = this.iconSize,
        passedIcon: IconGraphic = this.passedIcon,
        failedIcon: IconGraphic = this.failedIcon,
        skippedIcon: IconGraphic = this.skippedIcon,
        passedStatus: String = this.passedStatus,
        failedStatus: String = this.failedStatus,
        skippedStatus: String = this.skippedStatus,
        testStyle: TextStyle = this.testStyle,
        testColor: Color = this.testColor,
        testGap: Dp = this.testGap,
        testIndent: Dp = this.testIndent,
        messageStyle: TextStyle = this.messageStyle,
        messageColor: Color = this.messageColor,
        stackStyle: TextStyle = this.stackStyle,
        stackColor: Color = this.stackColor,
        failureIndent: Dp = this.failureIndent,
    ): TestResultsStyle = TestResultsStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        summaryStyle = summaryStyle,
        passedLabel = passedLabel,
        failedLabel = failedLabel,
        skippedLabel = skippedLabel,
        passedColor = passedColor,
        failedColor = failedColor,
        skippedColor = skippedColor,
        durationStyle = durationStyle,
        durationColor = durationColor,
        duration = duration,
        barHeight = barHeight,
        barShape = barShape,
        barTrack = barTrack,
        barPassed = barPassed,
        barFailed = barFailed,
        barSkipped = barSkipped,
        disclosure = disclosure,
        suiteStyle = suiteStyle,
        suiteColor = suiteColor,
        suiteCount = suiteCount,
        countStyle = countStyle,
        countColor = countColor,
        iconSize = iconSize,
        passedIcon = passedIcon,
        failedIcon = failedIcon,
        skippedIcon = skippedIcon,
        passedStatus = passedStatus,
        failedStatus = failedStatus,
        skippedStatus = skippedStatus,
        testStyle = testStyle,
        testColor = testColor,
        testGap = testGap,
        testIndent = testIndent,
        messageStyle = messageStyle,
        messageColor = messageColor,
        stackStyle = stackStyle,
        stackColor = stackColor,
        failureIndent = failureIndent,
    )

    override fun equals(other: Any?): Boolean = other is TestResultsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TestResultsStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "summaryStyle=$summaryStyle, " +
        "passedLabel=$passedLabel, " +
        "failedLabel=$failedLabel, " +
        "skippedLabel=$skippedLabel, " +
        "passedColor=$passedColor, " +
        "failedColor=$failedColor, " +
        "skippedColor=$skippedColor, " +
        "durationStyle=$durationStyle, " +
        "durationColor=$durationColor, " +
        "duration=$duration, " +
        "barHeight=$barHeight, " +
        "barShape=$barShape, " +
        "barTrack=$barTrack, " +
        "barPassed=$barPassed, " +
        "barFailed=$barFailed, " +
        "barSkipped=$barSkipped, " +
        "disclosure=$disclosure, " +
        "suiteStyle=$suiteStyle, " +
        "suiteColor=$suiteColor, " +
        "suiteCount=$suiteCount, " +
        "countStyle=$countStyle, " +
        "countColor=$countColor, " +
        "iconSize=$iconSize, " +
        "passedIcon=$passedIcon, " +
        "failedIcon=$failedIcon, " +
        "skippedIcon=$skippedIcon, " +
        "passedStatus=$passedStatus, " +
        "failedStatus=$failedStatus, " +
        "skippedStatus=$skippedStatus, " +
        "testStyle=$testStyle, " +
        "testColor=$testColor, " +
        "testGap=$testGap, " +
        "testIndent=$testIndent, " +
        "messageStyle=$messageStyle, " +
        "messageColor=$messageColor, " +
        "stackStyle=$stackStyle, " +
        "stackColor=$stackColor, " +
        "failureIndent=$failureIndent)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        summaryStyle,
        passedLabel,
        failedLabel,
        skippedLabel,
        passedColor,
        failedColor,
        skippedColor,
        durationStyle,
        durationColor,
        duration,
        barHeight,
        barShape,
        barTrack,
        barPassed,
        barFailed,
        barSkipped,
        disclosure,
        suiteStyle,
        suiteColor,
        suiteCount,
        countStyle,
        countColor,
        iconSize,
        passedIcon,
        failedIcon,
        skippedIcon,
        passedStatus,
        failedStatus,
        skippedStatus,
        testStyle,
        testColor,
        testGap,
        testIndent,
        messageStyle,
        messageColor,
        stackStyle,
        stackColor,
        failureIndent,
    )
}
