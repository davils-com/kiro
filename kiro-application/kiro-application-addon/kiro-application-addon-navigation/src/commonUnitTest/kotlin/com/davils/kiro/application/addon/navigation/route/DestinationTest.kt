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

package com.davils.kiro.application.addon.navigation.route

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Mode
import com.davils.kiro.application.addon.navigation.fixture.ModeRoute
import com.davils.kiro.application.addon.navigation.fixture.Modes
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.SearchRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.scalarTexts
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.property.Arb
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll

private const val SECRET: String = "s3cr3t"
private const val PROJECTS: String = "projects"
private const val PROJECT_PATH: String = "projects/{name}"
private const val SERVER_ID: Long = 3
private const val LONGEST: Int = 32

private fun link(text: String): RouteLink = checkNotNull(RouteLink.parse(text).getOrNull())

private fun isSegment(text: String): Boolean {
    val isDots = text == "." || text == ".."
    return !isDots && text.none { character -> character == '/' || character == '\\' || character.isISOControl() }
}

private val texts: Arb<String> = scalarTexts(1..LONGEST).filter(::isSegment)

class DestinationTest : FunSpec({
    context("linkOf and routeOf") {
        test("read back every route they write") {
            checkAll(Arb.long()) { id ->
                val written = checkNotNull(ServerPage.linkOf(ServerRoute(id)))
                written.text shouldBe "/servers/$id"
                ServerPage.routeOf(link(written.text)) shouldBe ServerRoute(id)
            }
            checkAll(texts) { text ->
                val route = SearchRoute(text = text, page = text.length)
                Search.routeOf(checkNotNull(Search.linkOf(route))) shouldBe route
            }
        }

        test("write an optional query parameter only when it has a value") {
            Search.linkOf(SearchRoute(text = "a b"))?.text shouldBe "/search/a%20b"
            Search.linkOf(SearchRoute(text = "a", page = 2))?.text shouldBe "/search/a?page=2"
            Search.routeOf(link("/search/a")) shouldBe SearchRoute(text = "a")
        }

        test("write the root and the constants of an enum") {
            Home.linkOf(HomeRoute)?.text shouldBe "/"
            Home.routeOf(link("/")) shouldBe HomeRoute
            Modes.linkOf(ModeRoute(Mode.Write))?.text shouldBe "/modes/Write"
        }

        test("refuse links of another shape, unknown query parameters and refused values") {
            ServerPage.routeOf(link("/servers")) shouldBe null
            ServerPage.routeOf(link("/servers/3/logs")) shouldBe null
            ServerPage.routeOf(link("/server/3")) shouldBe null
            ServerPage.routeOf(link("/servers/x")) shouldBe null
            ServerPage.routeOf(link("/servers/03")) shouldBe null
            ServerPage.routeOf(link("/servers/3?id=3")) shouldBe null
            Search.routeOf(link("/search/a?page=x")) shouldBe null
            Search.routeOf(link("/search/a?sort=x")) shouldBe null
        }

        test("contain the failures of the codec") {
            val throwing = destination<ProjectRoute, NoController>(id = PROJECTS, path = PROJECT_PATH) {
                content { _ -> }
                val _ = parameter(name = "name", type = ParameterTypes.text(maxLength = 4))
                encode { _ -> error(SECRET) }
                decode { error(SECRET) }
                title { _ -> error(SECRET) }
            }
            throwing.linkOf(ProjectRoute("a")) shouldBe null
            throwing.routeOf(link("/projects/a")) shouldBe null
            throwing.titleOf(ProjectRoute("a")).literal shouldBe PROJECTS
        }

        test("fail a link when a path parameter is unwritten or a value is refused") {
            val partial = destination<ProjectRoute, NoController>(id = PROJECTS, path = PROJECT_PATH) {
                content { _ -> }
                val name = parameter(name = "name", type = ParameterTypes.text(maxLength = 4))
                encode { project -> if (project.name.isNotEmpty()) set(name, project.name) }
                decode { ProjectRoute(get(name)) }
            }
            partial.linkOf(ProjectRoute("")) shouldBe null
            partial.linkOf(ProjectRoute("abcde")) shouldBe null
            partial.linkOf(ProjectRoute("a/b")) shouldBe null
            partial.routeOf(link("/projects/abcde")) shouldBe null
        }

        test("refuse a parameter of another destination") {
            val captured = mutableListOf<Parameter<Long>>()
            val _ = destination<ServerRoute, NoController>(id = "other", path = "other/{id}") {
                content { _ -> }
                val id = parameter(name = "id", type = ParameterTypes.Long)
                captured += id
                encode { route -> set(id, route.id) }
                decode { ServerRoute(get(id)) }
            }
            val other = captured.single()
            val foreign = destination<ServerRoute, NoController>(id = PROJECTS, path = PROJECTS) {
                content { _ -> }
                encode { route -> set(other, route.id) }
                decode { ServerRoute(get(other)) }
            }
            foreign.linkOf(ServerRoute(1)) shouldBe null
            foreign.routeOf(link("/projects")) shouldBe null
        }
    }

    context("titleOf") {
        test("uses the title of the destination or its id") {
            ServerPage.titleOf(ServerRoute(SERVER_ID)).literal shouldBe "Server $SERVER_ID"
            Home.titleOf(HomeRoute).literal shouldBe "home"
        }
    }

    context("the description") {
        test("keeps what it declares") {
            ServerPage.id shouldBe "servers.detail"
            ServerPage.path shouldBe PathTemplate.parse("servers/{id}")
            ServerPage.routeClass shouldBe ServerRoute::class
            ServerPage.controllerClass shouldBe NoController::class
            ServerPage.presentation shouldBe Presentation.Page
            ServerPage.parameters.map { parameter -> parameter.toString() } shouldBe listOf("Parameter(id, long, Path)")
        }

        test("refuses an invalid id and an invalid path") {
            codesOf {
                destination<HomeRoute, NoController>(id = "Home", path = "/") {
                    content { _ -> }
                    decode { HomeRoute }
                }
            } shouldBe setOf(ViolationCodes.INVALID_ID, ViolationCodes.INVALID_PATH)
        }

        test("refuses a destination without content and keeps the content it declares") {
            codesOf { destination<HomeRoute, NoController>(id = "home", path = "") { decode { HomeRoute } } } shouldBe
                setOf(ViolationCodes.MISSING_CONTENT)
            val shown: @Composable (NoController) -> Unit = { _ -> }
            val home = destination<HomeRoute, NoController>(id = "home", path = "") {
                content(shown)
                decode { HomeRoute }
            }
            home.content shouldBe shown
        }

        test("refuses a destination that does not say how its controller is created") {
            codesOf {
                destination<HomeRoute, Editor>(id = "home", path = "") {
                    content { _ -> }
                    decode { HomeRoute }
                }
            } shouldBe setOf(ViolationCodes.MISSING_CONTROLLER)
        }

        test("refuses a missing codec") {
            codesOf {
                destination<ServerRoute, NoController>(id = "servers", path = "servers/{id}") {
                    content { _ -> }
                    val _ = parameter(name = "id", type = ParameterTypes.Long)
                }
            } shouldBe setOf(ViolationCodes.MISSING_DECODER, ViolationCodes.MISSING_ENCODER)
        }

        test("refuses parameters that are invalid, doubled or unbound") {
            val codes = codesOf {
                destination<ServerRoute, NoController>(id = "servers", path = "servers/{id}/{other}") {
                    content { _ -> }
                    val id = parameter(name = "id", type = ParameterTypes.Long)
                    val _ = query(name = "id", type = ParameterTypes.Long)
                    val _ = query(name = "Bad", type = ParameterTypes.Long)
                    encode { route -> set(id, route.id) }
                    decode { ServerRoute(get(id)) }
                }
            }
            codes shouldContain ViolationCodes.INVALID_PARAMETER
            codes shouldContain ViolationCodes.DUPLICATE_PARAMETER
            codes shouldContain ViolationCodes.UNBOUND_PARAMETER
        }

        test("refuses too many parameters") {
            codesOf {
                destination<HomeRoute, NoController>(id = "home", path = "") {
                    content { _ -> }
                    repeat(Limits.MAX_QUERY_PARAMETERS + 1) { index ->
                        val _ = query(name = "p$index", type = ParameterTypes.Int)
                    }
                    encode { _ -> }
                    decode { HomeRoute }
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY)
        }

        test("closes once it is built") {
            val builder = DestinationBuilder(
                id = "home",
                path = "",
                routeClass = HomeRoute::class,
                controllerClass = NoController::class,
            )
            builder.decode { HomeRoute }
            builder.content { _ -> }
            val _ = builder.build()
            listOf<() -> Unit>(
                { builder.presentation = Presentation.Dialog },
                { builder.title { _ -> "" } },
                { builder.encode { _ -> } },
                { builder.decode { HomeRoute } },
                { val _ = builder.query(name = "a", type = ParameterTypes.Int) },
                { builder.controller { _ -> NoController } },
                { builder.content { _ -> } },
                { builder.guard { _ -> GuardDecision.Allow } },
                { builder.sections { } },
            ).forEach { change -> shouldThrow<IllegalStateException> { change() } }
        }

        test("shows only its id") {
            ServerPage.toString() shouldBe "Destination(servers.detail)"
            ServerPage.toString() shouldNotContain SECRET
        }
    }
})
