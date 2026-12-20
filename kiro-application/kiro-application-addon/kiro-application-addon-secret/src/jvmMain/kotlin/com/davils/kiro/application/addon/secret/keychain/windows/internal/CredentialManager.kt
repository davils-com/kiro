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

package com.davils.kiro.application.addon.secret.keychain.windows.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.ForeignResult
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val GENERIC: Int = 1

private const val THIS_COMPUTER: Int = 2

private const val SIZE: Long = 80

private const val TYPE: Long = 4

private const val TARGET: Long = 8

private const val BLOB_SIZE: Long = 32

private const val BLOB: Long = 40

private const val PERSIST: Long = 48

private const val USER: Long = 72

@DavilsPlatformBinding
internal object CredentialManager : Credentials {
    private val library: SymbolLookup by lazy { Foreign.library("advapi32") }

    override fun read(target: String): CredentialAnswer = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ValueLayout.ADDRESS)
        val result = Foreign.checked(symbol("CredReadW"), listOf(arena.text(target), GENERIC, 0, found))
        val error = errorOf(result)
        val credential = found.get(ValueLayout.ADDRESS, 0).takeIf { error == CredentialError.NONE }
        val value = credential?.let { pointer -> taken(pointer.reinterpret(SIZE)) }
        credential?.let { pointer -> Foreign.run(symbol("CredFree"), listOf(pointer)) }
        CredentialAnswer(error = error, value = value)
    }

    override fun write(target: String, user: String, value: ByteArray): Int = Arena.ofConfined().use { arena ->
        val blob = arena.allocate(value.size.toLong()).copyFrom(MemorySegment.ofArray(value))
        val credential = arena.allocate(SIZE, ValueLayout.ADDRESS.byteSize())
        credential.set(ValueLayout.JAVA_INT, TYPE, GENERIC)
        credential.set(ValueLayout.ADDRESS, TARGET, arena.text(target))
        credential.set(ValueLayout.JAVA_INT, BLOB_SIZE, value.size)
        credential.set(ValueLayout.ADDRESS, BLOB, blob)
        credential.set(ValueLayout.JAVA_INT, PERSIST, THIS_COMPUTER)
        credential.set(ValueLayout.ADDRESS, USER, arena.text(user))
        val result = Foreign.checked(symbol("CredWriteW"), listOf(credential, 0))
        blob.fill(0)
        errorOf(result)
    }

    override fun delete(target: String): Int = Arena.ofConfined().use { arena ->
        errorOf(Foreign.checked(symbol("CredDeleteW"), listOf(arena.text(target), GENERIC, 0)))
    }

    private fun taken(credential: MemorySegment): ByteArray {
        val size = credential.get(ValueLayout.JAVA_INT, BLOB_SIZE)
        val blob = credential.get(ValueLayout.ADDRESS, BLOB).reinterpret(size.toLong())
        val bytes = blob.toArray(ValueLayout.JAVA_BYTE)
        blob.fill(0)
        return bytes
    }

    private fun errorOf(result: ForeignResult): Int = CredentialError.NONE.takeIf { result.value != 0 } ?: result.error

    private fun Arena.text(value: String): MemorySegment = allocateFrom(value, Charsets.UTF_16LE)

    private fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()
}
