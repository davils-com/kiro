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

package com.davils.kiro.application.addon.desktop

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.desktop.fixture.Home
import com.davils.kiro.application.addon.desktop.fixture.Main
import com.davils.kiro.application.addon.desktop.fixture.mark
import com.davils.kiro.application.addon.desktop.fixture.scoped
import com.davils.kiro.application.addon.desktop.notification.NotificationRefusal
import com.davils.kiro.application.addon.desktop.notification.NotificationRoute
import com.davils.kiro.application.addon.desktop.notification.notification
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.testing.testApplication
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

private const val LEDGER: String = "Opening the ledger"

private val Billing = createAddon(id = "com.acme.billing") { start { "billing" } }

private fun HostBuilder.navigation() {
    install(Navigation) {
        windows(Main)
        destinations(Home)
        ui {}
    }
}

private fun configured(describe: DesktopBuilder.() -> Unit): DesktopConfiguration {
    val builder = DesktopBuilder()
    builder.describe()
    return builder.build()
}

private fun codesOf(describe: DesktopBuilder.() -> Unit): Map<String, String> {
    val refusal = shouldThrow<ValidationException> { configured(describe) }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

class DesktopTest : FunSpec({
    context("the addon") {
        test("is installed next to a navigation with an interface and hands out the desktop") {
            scoped { scope ->
                val application = testApplication(scope) {
                    kaddon {
                        install(Billing)
                        navigation()
                        install(Desktop) {
                            splash { step(Billing, LEDGER) }
                            tray { icon { mark } }
                        }
                    }
                }
                application.start().failureOrNull() shouldBe null
                val shell = checkNotNull(application.host.addons.find(Desktop))
                shell.trayVisibility.value shouldBe false
                val sent = shell.notifications.send(notification("Done"))
                sent.getOrNull()?.route shouldBe NotificationRoute.Tray
                "$shell" shouldBe "DesktopShell(trayVisibility=false, Notifications(Tray))"
                application.stop().isClean shouldBe true
            }
        }

        test("sends no notification without a tray and without those of the system") {
            scoped { scope ->
                val application = testApplication(scope) {
                    kaddon {
                        navigation()
                        install(Desktop) { splash() }
                    }
                }
                application.start().failureOrNull() shouldBe null
                val shell = checkNotNull(application.host.addons.find(Desktop))
                val sent = shell.notifications.send(notification("Done"))
                sent.failureOrNull() shouldBe NotificationRefusal.Unavailable
                val _ = application.stop()
            }
        }

        test("is refused without an interface, in a plain host and with a step of an addon that is not installed") {
            scoped { scope ->
                shouldThrow<ValidationException> {
                    testApplication(scope) { kaddon { install(Desktop) { splash() } } }
                }
                shouldThrow<ValidationException> { testHost(scope) { install(Desktop) { splash() } } }
                val refusal = shouldThrow<ValidationException> {
                    testApplication(scope) {
                        kaddon {
                            navigation()
                            install(Desktop) { splash { step(Billing, LEDGER) } }
                        }
                    }
                }
                val paths = refusal.report.violations.map { violation -> "${violation.path}" }
                paths shouldBe listOf("""addons["com.davils.kiro.navigation"].addons["com.acme.billing"]""")
            }
        }
    }

    context("the description") {
        test("keeps what it was given and shows only counts") {
            val configuration = configured {
                splash {
                    minimumDuration = 2.seconds
                    step(Billing, LEDGER)
                }
                tray {
                    icon { mark }
                    tooltip = "Studio"
                }
            }
            "$configuration" shouldBe "DesktopConfiguration(splash=true, tray=true, notifications=false)"
            checkNotNull(configuration.splash).toString() shouldBe "SplashConfiguration(steps=1, minimumDuration=2s)"
            checkNotNull(configuration.tray).toString() shouldBe "TrayConfiguration(hasTooltip=true)"
            configuration.tray.tooltip shouldBe "Studio"
            "${configured {}}" shouldBe "DesktopConfiguration(splash=false, tray=false, notifications=false)"
        }

        test("shows in its block what was set before") {
            val _ = configured {
                splash {
                    val unset = listOf(name, version, subtitle, edition, vendor, copyright)
                    unset.filterNotNull() shouldBe emptyList()
                    vendor = "Davils"
                    vendor shouldBe "Davils"
                }
                tray {
                    icon { mark }
                    tooltip shouldBe null
                }
            }
        }

        test("takes the splash screen and the tray once") {
            codesOf {
                splash()
                splash()
                tray { icon { mark } }
                tray { icon { mark } }
            } shouldBe mapOf(
                "splash" to ViolationCode.DUPLICATE.value,
                "tray" to ViolationCode.DUPLICATE.value,
            )
        }

        test("refuses texts, times and steps beyond their limits") {
            codesOf {
                splash {
                    name = " "
                    vendor = "a\nb"
                    copyright = "a".repeat(Limits.MAX_TEXT_LENGTH + 1)
                    minimumDuration = 1.hours
                    settleDuration = -1.hours
                    step(Billing, "")
                    step(Billing.id, "Again")
                }
            } shouldBe mapOf(
                "splash.name" to ViolationCodes.INVALID_TEXT.value,
                "splash.vendor" to ViolationCodes.INVALID_TEXT.value,
                "splash.copyright" to ViolationCodes.INVALID_TEXT.value,
                "splash.minimumDuration" to ViolationCodes.INVALID_DURATION.value,
                "splash.settleDuration" to ViolationCodes.INVALID_DURATION.value,
                "splash.steps[0].label" to ViolationCodes.INVALID_TEXT.value,
                "splash.steps" to ViolationCodes.DUPLICATE_STEP.value,
            )
            codesOf {
                splash {
                    for (index in 0..Limits.MAX_STEPS) step(AddonId("com.acme.a$index"), "Step $index")
                }
            } shouldBe mapOf("splash.steps" to ViolationCodes.TOO_MANY_STEPS.value)
        }

        test("needs an icon for the tray") {
            codesOf { tray { tooltip = "" } } shouldBe mapOf(
                "tray.tooltip" to ViolationCodes.INVALID_TEXT.value,
                "tray.icon" to ViolationCodes.MISSING_ICON.value,
            )
        }
    }
})
