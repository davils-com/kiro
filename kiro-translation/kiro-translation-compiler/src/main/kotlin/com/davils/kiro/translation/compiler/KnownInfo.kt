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

package com.davils.kiro.translation.compiler

import com.davils.katalog.files.DiskEntry
import com.davils.katalog.files.Entry
import com.davils.katalog.files.FileInfo
import com.davils.katalog.files.attempt
import com.davils.katalog.files.getOrNull
import com.davils.katalog.files.info

internal suspend fun DiskEntry.knownInfo(): FileInfo? = attempt { info() }.getOrNull()

internal suspend fun Entry.knownInfo(): FileInfo? = attempt { info() }.getOrNull()
