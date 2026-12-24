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

package com.davils.kiro.platform.web.drive.internal

internal object BridgeReply {
    private const val ANSWER: String = "a"
    private const val FAILURE: String = "f"
    private const val MESSAGE: String = "t"

    fun answer(id: String, text: String): String = "$ANSWER\n$id\n$text"

    fun failure(id: String, text: String): String = "$FAILURE\n$id\n$text"

    fun message(name: String, text: String): String = "$MESSAGE\n$name\n$text"
}
