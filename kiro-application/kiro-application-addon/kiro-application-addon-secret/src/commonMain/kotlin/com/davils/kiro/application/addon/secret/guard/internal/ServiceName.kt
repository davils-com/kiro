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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.document.internal.VaultMark
import kotlinx.io.bytestring.ByteString
import kotlin.concurrent.Volatile

internal class ServiceName(val current: String) {
    @Volatile
    var former: String? = null
        private set

    @Volatile
    private var known: ByteString? = null

    fun follow(mark: VaultMark?) {
        former = mark?.service.takeUnless { name -> name == current }
        known = mark?.vaultId
    }

    fun isMarked(vaultId: ByteString): Boolean = known == vaultId
}
