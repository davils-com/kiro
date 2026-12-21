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

package com.davils.kiro.application.addon.secret.keychain.macos.internal

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val LIBRARY: String = "/System/Library/Frameworks/Security.framework/Security"

@DavilsPlatformBinding
internal object SecurityItems : KeychainItems {
    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }

    override fun read(entry: KeychainEntry, isProtected: Boolean): ItemAnswer = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ValueLayout.ADDRESS)
        val more = mapOf(
            constant("kSecReturnData") to CoreFoundation.yes,
            constant("kSecMatchLimit") to constant("kSecMatchLimitOne"),
        )
        val status = asked(entry, isProtected, more) { query ->
            Foreign.integer(symbol("SecItemCopyMatching"), listOf(query, found))
        }
        val data = found.get(ValueLayout.ADDRESS, 0).takeIf { status == ItemStatus.SUCCESS }
        val value = data?.let(CoreFoundation::taken)
        data?.let(CoreFoundation::release)
        ItemAnswer(status = status, value = value)
    }

    override fun add(entry: KeychainEntry, value: ByteArray, isProtected: Boolean): Int = holding(value) { data ->
        val access = constant("kSecAttrAccessibleWhenUnlockedThisDeviceOnly")
        val more = mapOf(constant("kSecValueData") to data, constant("kSecAttrAccessible") to access)
        asked(entry, isProtected, more) { query ->
            Foreign.integer(symbol("SecItemAdd"), listOf(query, MemorySegment.NULL))
        }
    }

    override fun update(entry: KeychainEntry, value: ByteArray, isProtected: Boolean): Int = holding(value) { data ->
        val change = CoreFoundation.dictionary(mapOf(constant("kSecValueData") to data))
        val status = asked(entry, isProtected) { query ->
            Foreign.integer(symbol("SecItemUpdate"), listOf(query, change))
        }
        CoreFoundation.release(change)
        status
    }

    override fun delete(entry: KeychainEntry, isProtected: Boolean): Int =
        asked(entry, isProtected) { query -> Foreign.integer(symbol("SecItemDelete"), listOf(query)) }

    private fun <T> holding(value: ByteArray, block: (MemorySegment) -> T): T {
        val data = CoreFoundation.data(value)
        try {
            return block(data)
        } finally {
            CoreFoundation.wipe(data)
            CoreFoundation.release(data)
        }
    }

    private fun asked(
        entry: KeychainEntry,
        isProtected: Boolean,
        more: Map<MemorySegment, MemorySegment> = emptyMap(),
        ask: (MemorySegment) -> Int,
    ): Int {
        val service = CoreFoundation.string(entry.service)
        val account = CoreFoundation.string(entry.account)
        val place = mapOf(
            constant("kSecClass") to constant("kSecClassGenericPassword"),
            constant("kSecAttrService") to service,
            constant("kSecAttrAccount") to account,
            constant("kSecAttrSynchronizable") to CoreFoundation.no,
        )
        val protection = mapOf(constant("kSecUseDataProtectionKeychain") to CoreFoundation.yes)
        val query = CoreFoundation.dictionary(place + protection.takeIf { isProtected }.orEmpty() + more)
        val status = ask(query)
        listOf(query, service, account).forEach(CoreFoundation::release)
        return status
    }

    private fun constant(name: String): MemorySegment = CoreFoundation.constant(library, name)

    private fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()
}
