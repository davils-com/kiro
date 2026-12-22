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

package com.davils.kiro.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.calendar.CalendarOptions
import com.davils.kiro.ui.components.calendar.LocalizedCalendarFormatter
import com.davils.kiro.ui.components.calendar.settled
import com.davils.kiro.ui.components.carousel.defaultCarouselStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.defaultCodeBlockStyle
import com.davils.kiro.ui.components.combobox.defaultComboboxStyle
import com.davils.kiro.ui.components.datepicker.DatePicker
import com.davils.kiro.ui.components.dialog.defaultDialogStyle
import com.davils.kiro.ui.components.fixture.SpokenTags
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.messagescroller.defaultMessageScrollerStyle
import com.davils.kiro.ui.components.questionnaire.defaultQuestionnaireStyle
import com.davils.kiro.ui.components.resizable.defaultResizableStyle
import com.davils.kiro.ui.components.select.SelectSize
import com.davils.kiro.ui.components.sidebar.defaultSidebarStyle
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.toast.defaultToastStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.FormatsProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

private val DAY: LocalDate = LocalDate(year = 2026, month = 3, day = 5)

private const val WEEK: Int = 10

private const val QUESTIONS: Int = 3

private fun textsOf(formats: Formats): List<String> {
    val theme = Theme.light().copy(formats = formats)
    val carousel = defaultCarouselStyle(theme)
    val code = defaultCodeBlockStyle(theme = theme, variant = CodeBlockVariant.Default, size = CodeBlockSize.Default)
    val questions = defaultQuestionnaireStyle(theme).labels
    return listOf(
        carousel.previousLabel,
        carousel.nextLabel,
        code.copyLabel,
        code.copiedLabel,
        defaultComboboxStyle(theme = theme, size = SelectSize.Default).searchPlaceholder,
        defaultDialogStyle(theme).closeLabel,
        defaultMessageScrollerStyle(theme).label,
        defaultResizableStyle(theme).junctionLabel,
        defaultSidebarStyle(theme).toggleLabel,
        defaultToastStyle(theme).closeLabel,
        questions.previous,
        questions.skip,
        questions.next,
        questions.submit,
        questions.required,
        questions.progress(1, QUESTIONS),
    )
}

@OptIn(ExperimentalTestApi::class)
class TranslatedComponentsTest : FunSpec({
    test("the default styles speak the language of their theme") {
        textsOf(formatsOf("de")) shouldContainExactly listOf(
            "Vorherige Folie",
            "Nächste Folie",
            "Kopieren",
            "Kopiert",
            "Suchen...",
            "Schließen",
            "Zum Ende scrollen",
            "Größe in beide Richtungen ändern",
            "Seitenleiste ein- oder ausblenden",
            "Schließen",
            "Zurück",
            "Überspringen",
            "Weiter",
            "Absenden",
            "Bitte beantworte diese Frage.",
            "Frage 1 von 3",
        )
        textsOf(Theme.light().formats) shouldContainExactly textsOf(formatsOf("en"))
    }

    test("a draft shows only where it is allowed, and every language has every text") {
        textsOf(formatsOf("fr")) shouldContainExactly textsOf(formatsOf("en"))
        val spoken = SpokenTags.map { tag -> textsOf(formatsOf(tag = tag, isDraftAllowed = true)) }
        spoken.distinct().size shouldBe SpokenTags.size
        spoken.flatten().all(String::isNotBlank) shouldBe true
    }

    test("equal themes have equal texts, so that a style does not change without a reason") {
        val language = formatsOf("de").language
        val styles = List(2) { defaultQuestionnaireStyle(Theme.light().copy(formats = Formats(language))) }
        styles.first() shouldBe styles.last()
        styles.first().hashCode() shouldBe styles.last().hashCode()
    }

    test("the calendar writes and counts its days as the language does") {
        val formatter = LocalizedCalendarFormatter(formatsOf("de"))
        formatter.caption(DAY.yearMonth) shouldBe "März 2026"
        DayOfWeek.entries.map(formatter::weekday) shouldBe listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
        formatter.day(DAY) shouldBe "Donnerstag, 5. März 2026"
        formatter.date(DAY) shouldBe "5. März 2026"
        formatter.dayOfMonth(DAY) shouldBe "5"
        formatter.weekNumber(WEEK) shouldBe "10"
        formatter.previousMonth() shouldBe "Zum vorherigen Monat"
        formatter.nextMonth() shouldBe "Zum nächsten Monat"
    }

    test("components without a style of their own texts follow the language too") {
        val first = mutableListOf<DayOfWeek>()
        runComposeUiTest {
            setContent {
                FormatsProvider(formats = formatsOf("de")) {
                    Themed {
                        first += CalendarOptions().settled().firstDayOfWeek
                        Column {
                            DatePicker(date = null, onDateChange = {})
                            DatePicker(date = DAY, onDateChange = {})
                            Spinner()
                        }
                    }
                }
            }
            onNodeWithText("Datum auswählen").assertExists()
            onNodeWithText("5. März 2026").assertExists()
            onNodeWithContentDescription("Wird geladen").assertExists()
        }
        first.last() shouldBe DayOfWeek.MONDAY
    }
})
