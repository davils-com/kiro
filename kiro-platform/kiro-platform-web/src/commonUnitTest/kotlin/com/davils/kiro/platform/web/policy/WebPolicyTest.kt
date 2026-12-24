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

package com.davils.kiro.platform.web.policy

import com.davils.kiro.platform.web.address.WebOrigin
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val PAGE: String = "https://a.com"
private const val PLANT: String = "http://plc.example"
private const val LONG_NAME: Int = 65
private const val CALL: String = "https://call.example.com"

private fun origin(text: String): WebOrigin = WebOrigin.parse(text).shouldNotBeNull()

class WebPolicyTest : FunSpec({
    test("nothing is allowed that nobody named") {
        val policy = WebPolicy.Default
        val purposes = listOf(policy.pages, policy.resources, policy.bridge, policy.downloads)

        purposes.all(OriginRules::isEmpty) shouldBe true
        policy.permissions shouldBe emptyMap()
        policy.profile shouldBe WebProfile.Temporary
        policy.isInspectable shouldBe false
        policy.isScriptAllowed shouldBe true
    }

    test("the resources are those of the pages unless someone names others") {
        val same = webPolicy { pages { allow(PAGE) } }
        val other = webPolicy {
            pages { allow(PAGE) }
            resources { allow("https://cdn.com") }
        }

        same.resources shouldBe same.pages
        other.resources.covers(origin(PAGE)) shouldBe false
        other.resources.covers(origin("https://cdn.com")) shouldBe true
    }

    test("http to another device needs its own word") {
        shouldThrow<IllegalArgumentException> { webPolicy { pages { allow(PLANT) } } }
        val policy = webPolicy {
            pages {
                allowInsecure(PLANT)
                allow("http://localhost:8080")
            }
        }

        policy.pages.covers(origin(PLANT)) shouldBe true
        policy.pages.covers(origin("http://localhost:8080")) shouldBe true
    }

    test("any secure origin is https and nothing else") {
        val pages = webPolicy { pages { allowAnySecure() } }.pages

        pages.covers(origin("https://anything.example")) shouldBe true
        pages.covers(origin("http://anything.example")) shouldBe false
        pages.covers(WebOrigin.Application) shouldBe false
    }

    test("the bridge goes only to origins with a name") {
        shouldThrow<IllegalArgumentException> { webPolicy { bridge { allowAnySecure() } } }
    }

    test("a permission goes to the origins it names") {
        val policy = webPolicy { permit(WebPermission.Camera) { allow(CALL) } }

        policy.grants(permission = WebPermission.Camera, origin = origin(CALL)) shouldBe true
        policy.grants(permission = WebPermission.Microphone, origin = origin(CALL)) shouldBe false
        policy.grants(permission = WebPermission.Camera, origin = origin(PAGE)) shouldBe false
    }

    test("a profile has a plain name") {
        WebProfile.Stored("tenant-7").name shouldBe "tenant-7"
        listOf("", "../x", "Tenant", "a".repeat(LONG_NAME)).forEach { name ->
            shouldThrow<IllegalArgumentException> { WebProfile.Stored(name) }
        }
    }
})
