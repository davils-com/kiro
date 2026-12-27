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

import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.ui.fixture.RecordingTarget
import com.davils.kiro.application.addon.navigation.ui.fixture.Scene
import com.davils.kiro.application.addon.navigation.ui.fixture.stageUiTest
import com.davils.kiro.application.addon.navigation.ui.internal.DesktopActivations
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kiro.application.core.activation.Activations
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.milliseconds

private const val ALLOWED: String = "kiro://app/servers/3"

private const val LATER: String = "kiro://app/servers/4"

private const val START: String = "kiro://"

private val UNREADABLE: List<String> =
    listOf("kiro://app/servers/3?q=a|b", "kiro://app/servers/{id}", "kiro://app/servers/3?q=100%")

private const val CALLS: Int = 2

private val FILE: FilePath = FilePath.parse("/data/inventory.kide", PathStyle.Posix)

private val APPLICATION: AddonId = AddonId("com.davils.kiro.application")

@OptIn(ExperimentalTestApi::class)
class DesktopActivationsTest : FunSpec({
    test("opens the allowed links and the files of an activation and shows a window on a handoff") {
        val activations = DesktopActivations()
        val target = RecordingTarget(isShownOnHandoff = true)
        val forwarded = Activation(ActivationSource.Forwarded, files = listOf(FILE), links = listOf(ALLOWED, "evil:x"))
        activations.handle(forwarded)
        activations.handle(Activation(ActivationSource.Launch, links = listOf(LATER)))
        coroutineScope {
            val following = launch { activations.follow(target) }
            withTimeout(WAIT.milliseconds) { target.links.first { links -> links.size == CALLS } }
            following.cancel()
        }
        target.links.value shouldBe listOf(ALLOWED, LATER)
        target.files shouldBe listOf(FILE)
        target.shown shouldBe 1
        activations.toString() shouldBe "DesktopActivations"
    }

    test("refuses an activation beyond the limit instead of dropping it without a word") {
        val activations = DesktopActivations()
        val activation = Activation(ActivationSource.Forwarded, links = listOf(ALLOWED))
        repeat(Limits.MAX_PENDING) { activations.handle(activation) }
        val refusal = shouldThrow<IllegalStateException> { activations.handle(activation) }
        refusal.message.orEmpty() shouldNotContain ALLOWED
    }

    test("tells how every link ended, also one that is not well-formed") {
        val results = CopyOnWriteArrayList<LinkResult>()
        val describe: Scene.() -> Unit = {
            desktop = { links(target = LinkTarget.Focused) { result -> results += result } }
        }
        stageUiTest(describe = describe) { stage ->
            waitUntil(timeoutMillis = WAIT) { stage.windows.titles.isNotEmpty() }
            val activations = checkNotNull(
                stage.application.host.addons
                    .find(APPLICATION, Activations::class),
            )
            (UNREADABLE + START).forEach { link ->
                val activation = Activation(ActivationSource.Forwarded, links = listOf(link))
                val _ = stage.real { activations.activate(activation) }
            }
            waitUntil(timeoutMillis = WAIT) { results.size == UNREADABLE.size + 1 }
            results.dropLast(1).filterNot { result -> result is LinkResult.Rejected } shouldBe emptyList()
            results.last().isSuccess shouldBe true
        }
    }

    test("leaves the windows as they are when the handoff is quiet") {
        val activations = DesktopActivations()
        val target = RecordingTarget(isShownOnHandoff = false)
        activations.handle(Activation(ActivationSource.Forwarded, links = listOf(ALLOWED)))
        coroutineScope {
            val following = launch { activations.follow(target) }
            withTimeout(WAIT.milliseconds) { target.links.first { links -> links.isNotEmpty() } }
            following.cancel()
        }
        target.shown shouldBe 0
    }

    test("opens the links and files that an activation of the application brings") {
        val calls = CopyOnWriteArrayList<String>()
        stageUiTest(
            describe = {
                desktop = {
                    openFiles { files -> calls += files.map { file -> file.name } }
                    links(target = LinkTarget.Focused) { result -> calls += "link ${result.isSuccess}" }
                }
            },
        ) { stage ->
            waitUntil(timeoutMillis = WAIT) { stage.windows.titles.isNotEmpty() }
            val activations = checkNotNull(
                stage.application.host.addons
                    .find(APPLICATION, Activations::class),
            )
            val activation = Activation(ActivationSource.Forwarded, files = listOf(FILE), links = listOf(ALLOWED))
            val _ = stage.real { activations.activate(activation) }
            waitUntil(timeoutMillis = WAIT) { calls.size == CALLS }
            calls shouldContainExactlyInAnyOrder listOf("inventory.kide", "link true")
            val window = stage.router.windows.windows.value
                .single()
            window.pages.stack.value.entries
                .last()
                .route shouldBe ServerRoute(id = 3)
        }
    }
})
