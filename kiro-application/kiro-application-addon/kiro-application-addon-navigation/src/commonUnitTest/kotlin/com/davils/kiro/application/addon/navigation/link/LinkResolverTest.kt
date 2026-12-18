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

package com.davils.kiro.application.addon.navigation.link

import com.davils.kiro.application.addon.navigation.fixture.Help
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Search
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.Servers
import com.davils.kiro.application.addon.navigation.link.internal.LinkResolver
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun linkOf(text: String): RouteLink = checkNotNull(RouteLink.parse(text).getOrNull())

class LinkResolverTest : FunSpec({
    context("the resolver of links") {
        test("builds a stack from the prefixes that destinations match") {
            val resolver = LinkResolver(listOf(Search, Help, ServerPage, Servers, Home))
            resolver.stackOf(linkOf("/servers/3")).map { target -> target.destination } shouldBe
                listOf(Home, Servers, ServerPage)
            resolver.stackOf(linkOf("/search/help")).map { target -> target.destination } shouldBe listOf(Home, Help)
            resolver.stackOf(linkOf("/search/a?page=x")) shouldBe emptyList()
            resolver.stackOf(linkOf("/search/a?unknown=1")) shouldBe emptyList()
            resolver.toString() shouldBe "LinkResolver(destinations=5)"
        }

        test("finds nothing without a root destination below a match") {
            val resolver = LinkResolver(listOf(ServerPage))
            resolver.stackOf(linkOf("/servers/3")).map { target -> target.destination } shouldBe listOf(ServerPage)
            resolver.targetOf(linkOf("/")) shouldBe null
        }
    }
})
