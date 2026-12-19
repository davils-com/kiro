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

package com.davils.kiro.application.gradle.translation

import com.davils.kiro.application.gradle.fixture.Consumer
import com.davils.kiro.application.gradle.fixture.Shop
import com.davils.kiro.application.gradle.fixture.outcomeOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.testkit.runner.TaskOutcome

private const val BUILD: String = "build.gradle"

private const val CHECK: String = "kiroTranslationsCheck"

private const val LANGUAGE: String = """languages("de")"""

private const val DRAFT: String = """language("de") { draft = true }"""

private const val WARNING: String = """
kiroApplication {
    translations {
        outdated = com.davils.kiro.application.gradle.translation.OutdatedTranslations.Warn
    }
}
"""

class MultiplatformBuildTest : FunSpec({
    test("a multiplatform project compiles its messages for the JVM and the browser") {
        val consumer = Consumer.create()
        consumer.write(path = BUILD, content = Shop.build("multiplatform"))
        Shop.write(consumer = consumer, folder = "src/commonMain/translations")
        consumer.fail(CHECK).output shouldContain "text.outdated"
        val _ = consumer.build("kiroTranslationsReview")
        consumer.build(CHECK).outcomeOf(":$CHECK") shouldBe TaskOutcome.SUCCESS

        val result = consumer.build("compileKotlinJvm", "compileKotlinWasmJs")

        result.outcomeOf(":compileKotlinJvm") shouldBe TaskOutcome.SUCCESS
        result.outcomeOf(":compileKotlinWasmJs") shouldBe TaskOutcome.SUCCESS
        consumer.files("build/classes/kotlin/jvm/main/com/acme/shop") shouldContain "ShopTexts.class"
        consumer.files("build/generated/kiro/translations/resources") shouldContain
            "META-INF/licenses/unicode-cldr.txt"
    }

    test("a project takes the compiler and the runtime of the version of the plugin") {
        val consumer = Consumer.create()
        val build = Shop.build("jvm")
        val published = build.lines().filterNot { line -> "compilerClasspath" in line || "runtime = false" in line }
        consumer.write(path = BUILD, content = published.joinToString(System.lineSeparator()))
        Shop.write(consumer = consumer, folder = "src/main/translations")

        consumer.fail(CHECK).output shouldContain "com.davils:kiro-translation-compiler"
        consumer.build("dependencies", "--configuration", "implementation").output shouldContain
            "com.davils:kiro-translation-core"
    }

    test("a draft needs no review, and an outdated translation only warns where the build says so") {
        val consumer = Consumer.create()
        val draft = Shop.build("jvm").replace(oldValue = LANGUAGE, newValue = DRAFT)
        consumer.write(path = BUILD, content = draft)
        Shop.write(consumer = consumer, folder = "src/main/translations")
        consumer.fail(CHECK).output shouldContain "bar.yaml"

        consumer.write(path = BUILD, content = draft + WARNING)

        val checked = consumer.build(CHECK)
        checked.outcomeOf(":$CHECK") shouldBe TaskOutcome.SUCCESS
        checked.output shouldContain "bar.yaml"
    }
})
