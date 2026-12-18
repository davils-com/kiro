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

import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.LoggerName
import com.davils.kore.kheck.info
import com.davils.kore.kheck.record.LogEvent
import com.davils.kore.kheck.record.LogValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.ByteArrayOutputStream
import java.io.PrintStream

private fun written(block: (StandardErrorLogger) -> Unit): List<String> {
    val bytes = ByteArrayOutputStream()
    PrintStream(bytes, true, Charsets.UTF_8).use { stream -> block(StandardErrorLogger(stream = stream)) }
    val lines = bytes.toString(Charsets.UTF_8).lines()
    return lines.filter { line -> line.isNotEmpty() }
}

class StandardErrorLoggerTest : FunSpec({
    context("the logger of the gallery") {
        test("writes a line per record from the threshold up with its level, name, fields and cause") {
            val lines = written { root ->
                val logger = root.child("navigation")
                logger.info { "started" }
                logger.emit(LogLevel.Debug, LogEvent(message = "hidden"))
                logger.emit(LogLevel.Off, LogEvent(message = "never"))
                val fields = mapOf("window" to LogValue.Text("main"))
                logger.emit(LogLevel.Warn, LogEvent(message = "closed", fields = fields))
                root.emit(LogLevel.Error, LogEvent(message = "failed", cause = IllegalStateException("broken")))
            }
            lines shouldBe listOf(
                "INFO navigation: started",
                "WARN navigation: closed window=\"main\"",
                "ERROR root: failed (IllegalStateException: broken)",
            )
        }

        test("takes its name and threshold and names only them") {
            val logger = StandardErrorLogger(name = LoggerName("kiro-gallery"), threshold = LogLevel.Warn)
            logger.isEnabled(LogLevel.Info) shouldBe false
            logger.isEnabled(LogLevel.Error) shouldBe true
            logger.child("navigation").name shouldBe LoggerName("kiro-gallery.navigation")
            logger.toString() shouldBe "StandardErrorLogger(kiro-gallery, Warn)"
        }
    }
})
