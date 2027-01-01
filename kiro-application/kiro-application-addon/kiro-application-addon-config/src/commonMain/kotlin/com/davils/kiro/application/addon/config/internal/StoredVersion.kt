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

package com.davils.kiro.application.addon.config.internal

import com.davils.konfig.store.storage.ResourceRead

internal object StoredVersion {
    private val VERSION: Regex = Regex("""^["']?[$]version["']?\s*:\s*["']?(\d{1,9})""", RegexOption.MULTILINE)

    fun isNewer(read: ResourceRead, version: Int): Boolean {
        val text = (read as? ResourceRead.Present)?.text.orEmpty()
        val stored = VERSION.find(text) ?: return false
        return stored.groupValues.last().toInt() > version
    }
}
