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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonState
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.NavigationConfiguration
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.bench.standardNavigation
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.testing.FakeWindowPlatform
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.testing.ScreenMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val size: DpSize = DpSize(width = 10.dp, height = 10.dp)

private fun configured(block: NavigationBuilder.() -> Unit): NavigationConfiguration {
    val builder = NavigationBuilder()
    builder.standardNavigation()
    builder.block()
    return builder.build()
}

private fun problemsOf(block: NavigationBuilder.() -> Unit): Map<String, String> {
    val refusal = shouldThrow<ValidationException> { configured(block) }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

class InterfaceBuilderTest : FunSpec({
    test("an interface without a block of the desktop takes its defaults") {
        val shown = checkNotNull(configured { ui { shortcuts(MenuKey("primary")) } }.ui)
        val current = DesktopPlatform.current()
        "$shown" shouldBe
            "InterfaceConfiguration(platform=DesktopInterfaceConfiguration(platform=$current), shortcuts=1)"
        configured {}.ui shouldBe null
    }

    test("the platform of the navigation stays that of the desktop unless it is set") {
        configured { ui {} }.platform shouldBe WindowPlatform.MULTIPLE
        val platform = FakeWindowPlatform()
        configured {
            this.platform = platform
            ui {}
        }.platform shouldBe platform
    }

    test("an interface and a desktop are described once") {
        problemsOf {
            ui {}
            ui {}
        } shouldBe mapOf("ui" to ViolationCode.DUPLICATE.value)
        problemsOf {
            ui {
                desktop {}
                desktop {}
            }
        } shouldBe mapOf("ui.platform" to ViolationCode.DUPLICATE.value)
    }

    test("the name on the desktop is one line that is not blank") {
        val refused = mapOf("ui.platform.name" to ViolationCodes.INVALID_APPLICATION_NAME.value)
        val tooLong = "a".repeat(Limits.MAX_APPLICATION_NAME_LENGTH + 1)
        listOf(" ", "a\nb", tooLong).forEach { text ->
            problemsOf { ui { desktop { name = text } } } shouldBe refused
        }
        val _ = configured {
            ui {
                desktop {
                    name = "Studio"
                    platform = DesktopPlatform.MacOs
                    screens = ScreenMock()
                    minimumVisible = size
                }
            }
        }
    }

    test("a builder takes nothing once it is built") {
        val builder = DesktopInterfaceBuilder()
        builder.build().platform shouldBe DesktopPlatform.current()
        shouldThrow<IllegalStateException> { builder.name = "Studio" }
    }

    test("a start counts the addons that run") {
        val states = mapOf(AddonId("com.acme.a") to AddonState.Running, AddonId("com.acme.b") to AddonState.Starting)
        val start = ApplicationStart(addons = states)
        start.progress shouldBe 1f / states.size
        "$start" shouldBe "ApplicationStart(addons=2, progress=0.5, isFailed=false)"
        start.onClose()
        ApplicationStart(addons = emptyMap()).progress shouldBe 0f
    }
})
