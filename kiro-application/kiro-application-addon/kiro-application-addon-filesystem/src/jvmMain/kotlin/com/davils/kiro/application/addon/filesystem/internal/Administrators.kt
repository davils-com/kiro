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

import com.davils.katalog.files.FileInfo
import com.davils.katalog.files.Right

private const val SUPERUSER: String = "root"

internal class Administrators(private val owners: Set<String>, private val groups: Set<String>) {
    fun isOnlyTheirs(info: FileInfo): Boolean {
        val granted = info.permissions
        val isOwned = info.owner in owners
        val isGroupTrusted = info.group in groups || Right.Write !in granted?.group.orEmpty()
        return isOwned && isGroupTrusted && Right.Write !in granted?.others.orEmpty()
    }

    companion object {
        private const val WINDOWS_SYSTEM: String = "S-1-5-18"

        private const val WINDOWS_ADMINISTRATORS: String = "S-1-5-32-544"

        private const val WINDOWS_INSTALLER: String =
            "S-1-5-80-956008885-3418522649-1831038044-1853292631-2271478464"

        val OfThisSystem: Administrators = Administrators(
            owners = setOf(SUPERUSER, "0", WINDOWS_SYSTEM, WINDOWS_ADMINISTRATORS, WINDOWS_INSTALLER),
            groups = setOf(SUPERUSER, "0", "wheel", "admin"),
        )
    }
}
