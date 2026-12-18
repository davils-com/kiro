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
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.LoggerName
import com.davils.kore.kheck.record.LogEvent
import java.io.PrintStream

internal class StandardErrorLogger(
    override val name: LoggerName = LoggerName.ROOT,
    private val threshold: LogLevel = LogLevel.Info,
    private val stream: PrintStream = System.err,
) : Logger {
    override fun isEnabled(level: LogLevel): Boolean = level != LogLevel.Off && level.isAtLeast(threshold)

    override fun emit(level: LogLevel, event: LogEvent) {
        if (!isEnabled(level)) return
        val fields = event.fields.entries.joinToString(separator = "") { (key, value) -> " $key=$value" }
        val cause = event.cause?.let(::causeOf).orEmpty()
        stream.println("${level.name.uppercase()} ${name.value.ifEmpty { ROOT }}: ${event.message}$fields$cause")
    }

    override fun child(name: String): Logger = StandardErrorLogger(
        name = this.name.child(name),
        threshold = threshold,
        stream = stream,
    )

    override fun toString(): String = "StandardErrorLogger(${name.value}, $threshold)"

    private fun causeOf(cause: Throwable): String =
        " (${cause::class.simpleName.orEmpty()}: ${cause.message.orEmpty()})"

    private companion object {
        const val ROOT: String = "root"
    }
}
