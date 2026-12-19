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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.filesystem

import com.davils.kiro.application.addon.filesystem.internal.NoStorage
import com.davils.kiro.application.addon.filesystem.internal.Storage
import com.davils.kiro.application.addon.filesystem.internal.StorageSource
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.core.validation.violation.ViolationCode
import kotlin.time.Duration
import com.davils.katalog.core.FileSystemBuilder as KatalogBuilder

/**
 * The validated configuration of the addon [FileSystem].
 *
 * Immutable and thread-safe.
 *
 * @property application the name of the application in the paths of its storage; `null` for that of its identity.
 * @property isStorageMounted whether the storage of the application is mounted.
 * @property isVolatileAllowed whether the application starts with a storage in memory when it cannot reach its own.
 * @property changeablePolicy what happens when the user of the application can change the directory of the policy.
 * @property closeTimeout the longest wait for the file system when it closes.
 * @param blocks what the application sets of Katalog.
 * @param sources where the storage lies.
 * @since 1.0.0
 */
public class FileSystemConfiguration internal constructor(
    public val application: String?,
    public val isStorageMounted: Boolean,
    public val isVolatileAllowed: Boolean,
    public val changeablePolicy: ChangeablePolicy,
    public val closeTimeout: Duration,
    blocks: List<KatalogBuilder.() -> Unit>,
    sources: List<StorageSource>,
) : Validatable {
    private val katalog: List<KatalogBuilder.() -> Unit> = blocks.immutableList()

    private val storage: List<StorageSource> = sources.immutableList()

    internal fun configure(builder: KatalogBuilder) {
        katalog.forEach { block -> builder.block() }
    }

    internal fun storageOf(host: String): Storage {
        if (!isStorageMounted) return NoStorage
        return storage.first().storageOf(application ?: host)
    }

    override fun ValidationScope.validate() {
        val isPossible = closeTimeout.isPositive() && closeTimeout.isFinite()
        if (!isPossible) fail(::closeTimeout, "must be above zero and finite", ViolationCodes.INVALID_CLOSE_TIMEOUT)
        if (katalog.size > 1) fail(::katalog, "is declared more than once", ViolationCode.DUPLICATE)
        if (storage.size > 1) fail(::storage, "is declared more than once", ViolationCode.DUPLICATE)
    }

    /**
     * Shows what is mounted, never a path.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FileSystemConfiguration(isStorageMounted=$isStorageMounted, " +
        "isVolatileAllowed=$isVolatileAllowed, changeablePolicy=$changeablePolicy, closeTimeout=$closeTimeout)"
}
