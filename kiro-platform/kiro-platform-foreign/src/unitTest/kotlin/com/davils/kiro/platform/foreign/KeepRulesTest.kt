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

package com.davils.kiro.platform.foreign

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import java.lang.reflect.Method

private const val RULES: String = "/META-INF/proguard/kiro-platform-foreign.pro"

private const val CLASSES: Int = 4

private val rule: Regex = Regex("""class ([\w.]+) \{([^}]*)}""")

private fun signatureOf(method: Method): String {
    val parameters = method.parameterTypes.joinToString { type -> type.typeName }
    return "${method.returnType.typeName} ${method.name}($parameters);"
}

private fun signaturesOf(name: String): List<String> {
    val type = Class.forName(name, false, KeepRulesTest::class.java.classLoader)
    return type.declaredMethods.map(::signatureOf)
}

class KeepRulesTest : FunSpec({
    test("the rules of ProGuard name the methods the code has") {
        val rules = KeepRulesTest::class.java.getResourceAsStream(RULES).shouldNotBeNull()
        val text = rules.use { stream -> stream.readBytes().decodeToString() }
        val kept = rule.findAll(text).associate { found -> found.groupValues[1] to found.groupValues[2] }
        kept.entries shouldHaveSize CLASSES
        kept.forEach { [name, members] ->
            val lines = members.lines().map(String::trim)
            signaturesOf(name) shouldContainAll lines.filter(String::isNotEmpty)
        }
    }
})
