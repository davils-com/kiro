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

package com.davils.kiro.ui.core.accessibility

import com.davils.kiro.ui.core.accessibility.internal.CoalescingAnnouncer
import com.davils.kiro.ui.core.testing.AnnouncerMock
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

private const val SAVED: String = "Saved"

private const val SENT: String = "Sent"

class CoalescingAnnouncerTest : FunSpec({
    context("the announcer of the system") {
        test("says a text that is repeated at once only one time") {
            val time = TestTimeSource()
            val mock = AnnouncerMock()
            val announcer = CoalescingAnnouncer(announcer = mock, timeSource = time)

            announcer.announce(text = SAVED, urgency = Urgency.Polite)
            announcer.announce(text = SAVED, urgency = Urgency.Assertive)
            announcer.announce(text = " ", urgency = Urgency.Polite)
            announcer.announce(text = SENT, urgency = Urgency.Assertive)
            time += 1.seconds
            announcer.announce(text = SENT, urgency = Urgency.Polite)

            mock.announcements shouldBe listOf(
                SAVED to Urgency.Polite,
                SENT to Urgency.Assertive,
                SENT to Urgency.Polite,
            )
            "$announcer" shouldBe "Announcer"
        }

        test("is remembered by its mock, without its texts in a log") {
            val mock = AnnouncerMock()
            mock.announce(text = "s3cr3t", urgency = Urgency.Polite)
            "$mock" shouldBe "AnnouncerMock(announcements=1)"
            mock.clear()
            mock.announcements shouldBe emptyList()
        }
    }

    context("the preferences of a person") {
        test("ask for nothing by default and refuse a scale without a size") {
            val preferences = AccessibilityPreferences()

            preferences.contrast shouldBe Contrast.Standard
            preferences.palette shouldBe null
            listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach { scale ->
                shouldThrow<IllegalArgumentException> { AccessibilityPreferences(textScale = scale) }
                shouldThrow<IllegalArgumentException> { AccessibilityPreferences(interfaceScale = scale) }
            }
        }
    }
})
