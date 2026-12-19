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

package com.davils.kiro.application.addon.navigation.ui.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BasePathsTest : FunSpec({
    test("a base path is empty or a path without a slash at its end") {
        listOf("", "/console", "/a/b-c_d.e~f").all(::isBasePath) shouldBe true
        listOf("/", "console", "/console/", "//a", "/a?b", "/a b", "https://a.b").none(::isBasePath) shouldBe true
    }
})
