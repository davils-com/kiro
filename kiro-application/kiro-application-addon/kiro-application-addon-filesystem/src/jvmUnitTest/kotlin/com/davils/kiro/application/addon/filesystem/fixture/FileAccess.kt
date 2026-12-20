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

package com.davils.kiro.application.addon.filesystem.fixture

import com.davils.katalog.files.Entry
import com.davils.katalog.files.setReadOnly
import com.davils.katalog.files.toNioPath
import java.nio.file.Files
import java.nio.file.attribute.AclEntry
import java.nio.file.attribute.AclEntryPermission
import java.nio.file.attribute.AclEntryType
import java.nio.file.attribute.AclFileAttributeView

private val Writing: Set<AclEntryPermission> = setOf(AclEntryPermission.WRITE_DATA, AclEntryPermission.APPEND_DATA)

private fun Entry.accessList(): AclFileAttributeView? =
    Files.getFileAttributeView(path.toNioPath(), AclFileAttributeView::class.java)

private fun Entry.denial(): AclEntry {
    val system = path.toNioPath().fileSystem
    val names = system.userPrincipalLookupService
    val entry = AclEntry.newBuilder()
    val _ = entry.setType(AclEntryType.DENY)
    val _ = entry.setPrincipal(names.lookupPrincipalByName(System.getProperty("user.name")))
    val _ = entry.setPermissions(Writing)
    return entry.build()
}

internal suspend fun Entry.forbidWriting() {
    val access = accessList()
    access?.run { acl = listOf(denial()) + acl } ?: setReadOnly(true)
}

internal suspend fun Entry.allowWriting() {
    val access = accessList()
    access?.run { acl = acl - denial() } ?: setReadOnly(false)
}
