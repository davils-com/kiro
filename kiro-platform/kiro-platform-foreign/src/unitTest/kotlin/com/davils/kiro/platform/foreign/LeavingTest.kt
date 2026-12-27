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

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.management.ManagementFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

private const val WAIT: Long = 60

private fun leaving(): Process {
    val own = ProcessHandle.current().info()
    val java = own.command().orElseThrow()
    val known = ManagementFactory.getRuntimeMXBean().inputArguments.filter { argument ->
        argument.startsWith("-Djava.library.path=") || argument.startsWith("-Dkreate.jni.")
    }
    val command = listOf(java, "--enable-native-access=ALL-UNNAMED") + known + LeavingOpen::class.java.name
    val builder = ProcessBuilder(command).redirectErrorStream(true)
    builder.environment()["CLASSPATH"] = System.getProperty("java.class.path")
    return builder.start()
}

class LeavingTest : FunSpec({
    test("a process that leaves everything open ends in peace").config(
        enabled = isMacosSystemTest || isWindowsSystemTest,
    ) {
        val process = leaving()
        CompletableFuture.delayedExecutor(WAIT, TimeUnit.SECONDS).execute { val _ = process.destroyForcibly() }
        val told = process.inputReader().readText()
        withClue(told) { process.waitFor() shouldBe 0 }
    }
})
