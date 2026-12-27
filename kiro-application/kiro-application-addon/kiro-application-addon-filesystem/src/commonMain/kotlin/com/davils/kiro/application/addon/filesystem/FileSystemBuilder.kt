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

package com.davils.kiro.application.addon.filesystem

import com.davils.kiro.application.addon.filesystem.internal.StorageSource
import com.davils.kiro.application.addon.filesystem.internal.platformStorage
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.katalog.core.FileSystemBuilder as KatalogBuilder

/**
 * Describes the file system of the addon [FileSystem]. Every value has a default; on the JVM `directories { }` moves
 * the storage.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class FileSystemBuilder internal constructor() : ValidatingBuilder<FileSystemConfiguration>() {
    private val blocks: MutableList<KatalogBuilder.() -> Unit> = mutableListOf()
    private val sources: MutableList<StorageSource> = mutableListOf()

    override val subject: String get() = "file system"

    /**
     * The name of the application in the paths of its storage, a lower-case kebab name; the name of its identity by
     * default. An application that changes its name keeps its files by setting the old one here.
     *
     * Other addons take it as their default name too: `Secrets` for its entries in the keychain and `Autostart` for the
     * entry of the system. An application that names those itself has to keep these names as well.
     *
     * @since 1.0.0
     */
    public var application: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the storage of the application is mounted; `true` by default. Without it only the mounts of [katalog]
     * are there.
     *
     * @since 1.0.0
     */
    public var isStorageMounted: Boolean = true
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the application starts with a storage in memory when it cannot reach its own, such as in a browser
     * without a private file system; `false` by default, so that nothing the user enters is lost unnoticed. Everything
     * in memory is gone when the application ends, which the log says at the level `Warn` and the health as degraded.
     * The directories every user shares stay mounted from the disk, so a policy is enforced all the same.
     *
     * @since 1.0.0
     */
    public var isVolatileAllowed: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * What happens when the user of the application can change the directory of the policy or anything in it;
     * [ChangeablePolicy.Refuse] by default. A policy that cannot be checked always refuses the start.
     *
     * @since 1.0.0
     */
    public var changeablePolicy: ChangeablePolicy = ChangeablePolicy.Refuse
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * The longest wait for the file system when it closes, above zero; five seconds by default.
     *
     * @since 1.0.0
     */
    public var closeTimeout: Duration = DEFAULT_CLOSE_TIMEOUT
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Configures Katalog, at most once: further mounts, access rules, limits and the openers of archives. Its telemetry
     * and its logging are those of the host unless the block sets them.
     *
     * @param block the file system, as Katalog describes it.
     * @since 1.0.0
     */
    public fun katalog(block: KatalogBuilder.() -> Unit) {
        checkOpen()
        blocks += block
    }

    internal fun storeIn(source: StorageSource) {
        checkOpen()
        sources += source
    }

    override fun assemble(): FileSystemConfiguration = FileSystemConfiguration(
        application = application,
        isStorageMounted = isStorageMounted,
        isVolatileAllowed = isVolatileAllowed,
        changeablePolicy = changeablePolicy,
        closeTimeout = closeTimeout,
        blocks = blocks,
        sources = sources.toList().ifEmpty { listOf(platformStorage()) },
    )

    private companion object {
        val DEFAULT_CLOSE_TIMEOUT: Duration = 5.seconds
    }
}
