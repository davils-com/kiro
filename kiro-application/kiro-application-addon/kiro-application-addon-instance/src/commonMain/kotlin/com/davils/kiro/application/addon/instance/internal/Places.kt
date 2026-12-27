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

import com.davils.katalog.core.path.Path

private const val DIRECTORY: String = "state://instance"

internal class Places(machine: String? = null) {
    private val suffix: String = machine?.let { name -> "-$name" }.orEmpty()

    val directory: Path = Path.parse(DIRECTORY)

    val guard: Path = Path.parse("$DIRECTORY/instance$suffix.lock")

    val identity: Path = Path.parse("$DIRECTORY/instance$suffix.id")

    val ending: Path = Path.parse("$DIRECTORY/instance$suffix.ending")
}
