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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.katalog.files.PathStyle
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal val WAIT: Duration = 10.seconds

internal const val SCHEME: String = "myapp"

internal const val LINK: String = "myapp://servers/3"

internal const val PROFILE: String = "--profile"

internal const val MINIMIZED: String = "--minimized"

private val NEWLINE: String = Char(10).toString()

private val ABSOLUTE_ROOTS: Map<PathStyle, String> = mapOf(
    PathStyle.Posix to "/data/",
    PathStyle.Windows to "C:\\data\\",
)

internal fun yaml(vararg lines: String): String = lines.joinToString(separator = NEWLINE)

internal fun absolute(name: String): String = ABSOLUTE_ROOTS.getValue(PathStyle.current) + name
