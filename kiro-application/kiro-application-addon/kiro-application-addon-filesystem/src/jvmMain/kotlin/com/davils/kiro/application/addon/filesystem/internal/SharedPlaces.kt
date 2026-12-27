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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.FileException
import com.davils.katalog.files.FileKey
import com.davils.katalog.files.infoOrNull
import com.davils.katalog.local.localProvider
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class SharedPlaces(
    root: HostPath,
    administrators: Administrators,
    private val dispatcher: CoroutineDispatcher,
) : SharedStorage {
    private val disk: Disk = Disk(dispatcher)
    private val directory: SharedDirectory =
        SharedDirectory(directory = root, dispatcher = dispatcher, administrators = administrators)
    private val system: GuardedProvider = guarded(root)
    private val policy: GuardedProvider = guarded(root.resolve(SharedDirectory.POLICY))
    private val mutex: Mutex = Mutex()

    override suspend fun inspect(tolerance: ChangeablePolicy): PolicyState = mutex.withLock {
        try {
            val _ = system.settle(system.found())
            policyState(tolerance)
        } catch (_: FileException) {
            policy.withhold()
            PolicyState.Unchecked
        }
    }

    override fun mount(builder: FileSystemBuilder) {
        builder.mountShared(scheme = "system", guarded = system)
        builder.mountShared(scheme = SharedDirectory.POLICY, guarded = policy)
    }

    private suspend fun policyState(tolerance: ChangeablePolicy): PolicyState {
        val before = policy.found()
        val state = directory.state()
        val isTolerated = state == PolicyState.Changeable && tolerance == ChangeablePolicy.Warn
        val isAdmitted = state == PolicyState.Sound || isTolerated
        if (!isAdmitted) policy.withhold()
        val isSettled = isAdmitted && policy.settle(before)
        return state.takeIf { isSettled || !isAdmitted } ?: PolicyState.Unchecked
    }

    private fun guarded(place: HostPath): GuardedProvider {
        val identity: suspend () -> FileKey? = {
            val info = disk.directory("$place").infoOrNull()
            info?.takeIf { found -> found.isDirectory }?.key
        }
        return GuardedProvider(identity) {
            localProvider {
                root = place
                context = dispatcher
            }
        }
    }

    private fun FileSystemBuilder.mountShared(scheme: String, guarded: GuardedProvider) {
        mount(Scheme.of(scheme)) {
            isReadOnly = true
            provider = guarded
        }
    }
}
