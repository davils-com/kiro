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

package com.davils.kiro.gallery

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.gallery.fixture.click
import com.davils.kiro.gallery.fixture.first
import com.davils.kiro.gallery.fixture.galleryShown
import com.davils.kiro.gallery.fixture.type
import com.davils.kiro.gallery.fixture.waitFor
import com.davils.kiro.gallery.fixture.waitForGone
import io.kotest.core.spec.style.FunSpec

private const val SETTLE: Long = 1_000L

private const val ACCORDION_LABEL: String = "Accordion"

private const val ACCORDION: String = "AccordionDemo.kt"

private const val OVERVIEW: String = "Overview"

@OptIn(ExperimentalTestApi::class)
class GalleryTest : FunSpec({
    context("gallery") {
        test("starts on the overview and opens a demo from it") {
            galleryShown { _, _ ->
                waitFor(OVERVIEW)
                val breadcrumb = first("Breadcrumb")
                breadcrumb.performScrollTo()
                click(breadcrumb)
                waitFor("BreadcrumbDemo.kt")
                onAllNodesWithText("Navigation").assertCountEquals(2)
            }
        }

        test("switches between components and themes and walks back and forward") {
            galleryShown { _, _ ->
                waitFor(OVERVIEW)
                click(ACCORDION_LABEL)
                waitFor(ACCORDION)
                click("Dark")
                val trace = first("Trace")
                trace.performScrollTo()
                click(trace)
                waitFor("TraceDemo.kt")
                click(onAllNodesWithContentDescription("Back").onFirst())
                waitFor(ACCORDION)
                click(onAllNodesWithContentDescription("Forward").onFirst())
                waitFor("TraceDemo.kt")
            }
        }

        test("searches components and lists them by category") {
            galleryShown { _, _ ->
                waitFor(OVERVIEW)
                click(ACCORDION_LABEL)
                waitForGone(OVERVIEW)
                onNodeWithText("Overlays").assertExists()
                type("draw")
                onNodeWithText("Tabs").assertDoesNotExist()
                click("Drawer")
                waitFor("DrawerDemo.kt")
                type("zzz")
                onNodeWithText("No component matches \"drawzzz\".").assertExists()
            }
        }

        test("collapses a category") {
            galleryShown { _, _ ->
                waitFor(OVERVIEW)
                click(ACCORDION_LABEL)
                waitForGone(OVERVIEW)
                val feedback = first("Feedback")
                feedback.performScrollTo()
                click(feedback)
                mainClock.advanceTimeBy(SETTLE)
                waitForGone("Skeleton")
            }
        }

        test("follows deep links and shows a page for unknown demos") {
            galleryShown { router, window ->
                waitFor(OVERVIEW)
                val target = LinkTarget.Window(window.id)
                val _ = router.links.open(text = "/navigation/pagination", target = target)
                waitFor("PaginationDemo.kt")
                val _ = router.links.open(text = "/navigation/no-such-demo", target = target)
                waitFor("There is no such page")
                click("Show the overview")
                waitFor(OVERVIEW)
            }
        }

        test("opens a new window from the header") {
            galleryShown { router, _ ->
                waitFor(OVERVIEW)
                click(onAllNodesWithContentDescription("Open in a new window").onFirst())
                waitUntil(timeoutMillis = 10_000L) { router.windows.windows.value.size == 2 }
            }
        }
    }
})
