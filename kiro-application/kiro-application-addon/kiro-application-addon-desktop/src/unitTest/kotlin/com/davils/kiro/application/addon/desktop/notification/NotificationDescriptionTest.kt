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

package com.davils.kiro.application.addon.desktop.notification

import com.davils.kiro.application.addon.desktop.DesktopBuilder
import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val SECRET: String = "s3cr3t"

private const val OPEN: String = "open"

private const val LINES: String = "a\nb"

private fun codesOf(describe: () -> Unit): Map<String, String> {
    val refusal = shouldThrow<ValidationException> { describe() }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

private fun described(block: NotificationsBuilder.() -> Unit): NotificationsConfiguration {
    val builder = DesktopBuilder()
    builder.notifications(block)
    return checkNotNull(builder.build().notifications)
}

class NotificationDescriptionTest : FunSpec({
    context("the description of a notification") {
        test("shows none of its texts") {
            val found = notification(SECRET) {
                tag shouldBe null
                urgency shouldBe NotificationUrgency.Normal
                isSilent shouldBe false
                message(SECRET)
                action(id = OPEN, label = SECRET) {}
            }

            val shown = "$found ${found.actions.single()}"
            shown shouldBe "Notification(urgency=Normal, actions=1) NotificationAction(open)"
            shown shouldNotContain SECRET
        }

        test("refuses texts and actions that break a limit") {
            codesOf {
                val _ = notification(" ") {
                    tag = LINES
                    message("a".repeat(Limits.MAX_MESSAGE_LENGTH + 1))
                    repeat(Limits.MAX_ACTIONS) { action(id = "same", label = "Same") {} }
                    action(id = "", label = "") {}
                }
            } shouldBe mapOf(
                "tag" to ViolationCodes.INVALID_TEXT.value,
                "title" to ViolationCodes.INVALID_TEXT.value,
                "message" to ViolationCodes.INVALID_TEXT.value,
                "actions" to ViolationCodes.DUPLICATE_ACTION.value,
                "actions[3]" to ViolationCodes.INVALID_TEXT.value,
            )
        }
    }

    context("the description of the notifications") {
        test("has defaults and shows neither the id nor the name") {
            val found = described {
                listOf(applicationId, name) shouldBe listOf(null, null)
                permission shouldBe PermissionRequest.OnFirstNotification
                maximumPerMinute shouldBe NotificationsBuilder.DEFAULT_RATE
                name = SECRET
            }
            found.name shouldBe SECRET
            "$found" shouldBe "NotificationsConfiguration(permission=OnFirstNotification, maximumPerMinute=30)"
        }

        test("refuses an id that could leave its key, a name of several lines and a rate beyond its limits") {
            codesOf {
                val _ = described {
                    applicationId = """com.acme\..\Run"""
                    name = LINES
                    maximumPerMinute = 0
                }
            } shouldBe mapOf(
                "notifications.applicationId" to ViolationCodes.INVALID_APPLICATION_ID.value,
                "notifications.name" to ViolationCodes.INVALID_TEXT.value,
                "notifications.maximumPerMinute" to ViolationCodes.INVALID_RATE.value,
            )
        }

        test("makes an id of a name") {
            applicationIdOf("""Acme Studio\2""") shouldBe "Acme-Studio-2"
            isApplicationId("com.acme.studio") shouldBe true
            isApplicationId("") shouldBe false
            isApplicationId("a".repeat(Limits.MAX_APPLICATION_ID_LENGTH + 1)) shouldBe false
        }
    }
})
