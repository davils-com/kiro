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

import io.kotest.matchers.shouldBe
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.AclEntry
import java.nio.file.attribute.AclEntryPermission
import java.nio.file.attribute.AclEntryType
import java.nio.file.attribute.AclFileAttributeView
import java.nio.file.attribute.PosixFileAttributeView
import java.nio.file.attribute.PosixFilePermissions

private val Writing: Set<AclEntryPermission> = setOf(AclEntryPermission.WRITE_DATA, AclEntryPermission.APPEND_DATA)

private fun File.accessList(): AclFileAttributeView? =
    Files.getFileAttributeView(toPath(), AclFileAttributeView::class.java)

private fun File.denial(): AclEntry {
    val names = toPath().fileSystem.userPrincipalLookupService
    val entry = AclEntry.newBuilder()
    val _ = entry.setType(AclEntryType.DENY)
    val _ = entry.setPrincipal(names.lookupPrincipalByName(System.getProperty("user.name")))
    val _ = entry.setPermissions(Writing)
    return entry.build()
}

internal fun File.forbidWriting() {
    val access = accessList()
    access?.run { acl = listOf(denial()) + acl } ?: run { setWritable(false) shouldBe true }
}

internal fun File.allowWriting() {
    val access = accessList()
    access?.run { acl = acl - denial() } ?: run { setWritable(true) shouldBe true }
}

internal fun File.posixPermissions(): String? {
    val view = Files.getFileAttributeView(toPath(), PosixFileAttributeView::class.java)
    return view?.readAttributes()?.run { PosixFilePermissions.toString(permissions()) }
}
