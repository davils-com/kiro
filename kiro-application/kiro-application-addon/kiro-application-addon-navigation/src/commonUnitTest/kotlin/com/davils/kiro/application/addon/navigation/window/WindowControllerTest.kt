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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Reader
import com.davils.kiro.application.addon.navigation.fixture.Shelf
import com.davils.kiro.application.addon.navigation.fixture.Worker
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.core.controller.ControllerLifecycle
import com.davils.kiro.application.core.controller.NoController
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val LIBRARY: String = "library"

private const val BROKEN: String = "broken"

private val Library: WindowKind<Shelf> = windowKind(id = LIBRARY) {
    start(Home)
    controller { context -> Shelf(context) }
}

private val Files: Destination<FilesRoute, Reader> = screen(id = "files", sample = FilesRoute) {
    controller { context -> Reader(shelf = context.window?.controllerOf(Library)) }
}

class WindowControllerTest : FunSpec({
    coroutineTestScope = true

    context("the controller of a window") {
        test("is created per window with its context and is found by its kind") {
            desk {
                val first = router.open(Library).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val second = router.open(Library).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val shelf = checkNotNull(first.controllerOf(Library))
                shelf.add()
                shelf.context.window shouldBeSameInstanceAs first
                shelf.context.toString() shouldBe "WindowContext(library)"
                shelf.state.value.books shouldBe 1
                checkNotNull(second.controllerOf(Library)).state.value.books shouldBe 0
                first.controllerOf(kindOf(id = LIBRARY)) shouldBe null
            }
        }

        test("is there before the first page and is reached by its controller") {
            desk(Files) {
                val window = router.open(Library, FilesRoute).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val top = checkNotNull(window.pages.stack.value.top)
                top.controllerOf(Files)?.shelf shouldBe window.controllerOf(Library)
            }
        }

        test("knows the routes the window opens with before a page exists") {
            desk(Files) {
                val plain = router.open(Library).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val window = router.open(Library, FilesRoute).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val shelves = listOf(plain, window).map { opened -> checkNotNull(opened.controllerOf(Library)) }
                val routes = shelves.map { shelf -> shelf.context.routes }
                routes shouldBe listOf(listOf(HomeRoute), listOf(HomeRoute, FilesRoute))
            }
        }

        test("starts before the first page and stops with the window") {
            desk {
                val window = router.open(Library).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val shelf = checkNotNull(window.controllerOf(Library))
                shelf.lifecycle.value shouldBe ControllerLifecycle.Started
                router.close(window) shouldBe WindowCloseResult.Closed
                shelf.lifecycle.value shouldBe ControllerLifecycle.Stopped
            }
        }

        test("is reported when it fails to work or to stop, and the window closes anyway") {
            val failure = IllegalStateException(BROKEN)
            val workshop = windowKind<Worker>(id = "workshop") {
                start(Home)
                controller { _ -> Worker(end = { throw failure }) }
            }
            desk {
                val window = router.open(workshop).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                checkNotNull(window.controllerOf(workshop)).work { throw failure }
                router.close(window) shouldBe WindowCloseResult.Closed
                journal.contained.value shouldBe List(2) { ForeignCall.Controller to failure }
            }
        }

        test("refuses the window when it cannot be created") {
            val failure = IllegalStateException(BROKEN)
            val broken = windowKind<Shelf>(id = BROKEN) {
                start(Home)
                controller { _ -> throw failure }
            }
            desk {
                val refused = router.open(broken).shouldBeInstanceOf<WindowOpenResult.Refused>()
                val result = refused.navigation.shouldBeInstanceOf<NavigationResult.Failed>()
                result.stage shouldBe NavigationStage.Controller
                result.cause shouldBe failure
                windows shouldBe emptyList()
            }
        }
    }

    context("the description of a kind") {
        test("names the class of the controller") {
            Library.controllerClass shouldBe Shelf::class
            kindOf().controllerClass shouldBe NoController::class
        }

        test("closes once it is built") {
            val builder = WindowKindBuilder(id = "main", controllerClass = NoController::class)
            builder.start(Home)
            val _ = builder.build()
            shouldThrow<IllegalStateException> { builder.controller { _ -> NoController } }
        }

        test("refuses a kind that does not say how its controller is created") {
            codesOf { windowKind<Shelf>(id = LIBRARY) { start(Home, HomeRoute) } } shouldBe
                setOf(ViolationCodes.MISSING_CONTROLLER)
        }
    }

    context("a kind without a controller") {
        test("has the one that says so") {
            val plain = kindOf()
            desk {
                val window = router.open(plain).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.controllerOf(plain) shouldBe NoController
            }
        }
    }
})
