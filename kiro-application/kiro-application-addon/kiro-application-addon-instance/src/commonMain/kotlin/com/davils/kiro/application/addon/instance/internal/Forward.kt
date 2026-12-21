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

package com.davils.kiro.application.addon.instance.internal

import kotlinx.io.bytestring.ByteString

internal class Forward(
    val requestId: ByteString,
    val arguments: List<String>,
    val files: List<String>,
    val links: List<String>,
    val token: String?,
) {
    val count: Int get() = arguments.size + files.size + links.size

    override fun toString(): String =
        "Forward(arguments=${arguments.size}, files=${files.size}, links=${links.size}, token=${token != null})"
}
