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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.engine.systemWebEngine

private const val TRUE: String = "true"

internal val system: String
    get() = System.getProperty("os.name").substringBefore(' ')

internal val isMac: Boolean
    get() = system == "Mac"

internal val isRunner: Boolean
    get() = System.getenv("GITHUB_ACTIONS") == TRUE && system != "Linux"

val isEngineTest: Boolean
    get() = (System.getenv("KIRO_SYSTEM_TESTS") == TRUE || isRunner) && systemWebEngine().capabilities.isAvailable
