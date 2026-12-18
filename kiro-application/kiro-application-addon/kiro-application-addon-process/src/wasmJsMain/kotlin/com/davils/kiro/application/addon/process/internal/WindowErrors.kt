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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.process.internal

internal object WindowErrors : ErrorSource {
    private const val ERROR: String = "error"
    private const val REJECTION: String = "unhandledrejection"

    override fun listen(onError: (event: String, cause: Throwable) -> Unit): AutoCloseable {
        val listeners = listOf(ERROR, REJECTION).associateWith { event ->
            addErrorListener(event) { thrown -> onError(event, causeOf(thrown)) }
        }
        return AutoCloseable {
            listeners.forEach { [event, listener] -> removeErrorListener(event, listener) }
        }
    }

    private fun causeOf(thrown: JsAny?): Throwable =
        thrown?.toThrowableOrNull() ?: IllegalStateException("The browser reported an error without its cause")
}
