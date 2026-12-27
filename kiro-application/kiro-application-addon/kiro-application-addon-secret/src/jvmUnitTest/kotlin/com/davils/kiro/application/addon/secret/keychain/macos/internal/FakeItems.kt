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
package com.davils.kiro.application.addon.secret.keychain.macos.internal

import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import java.util.concurrent.CopyOnWriteArrayList

internal class FakeItems(
    private val isSigned: Boolean,
    private val failure: Int? = null,
    private val onRead: () -> Unit = {},
) : KeychainItems {
    val answers: MutableList<ByteArray> = CopyOnWriteArrayList()
    val protected: MutableMap<String, ByteArray> = mutableMapOf()
    val login: MutableMap<String, ByteArray> = mutableMapOf()

    override fun read(entry: KeychainEntry, isProtected: Boolean): ItemAnswer {
        onRead()
        val found = placeOf(isProtected)[entry.account]?.copyOf()
        found?.let(answers::add)
        return ItemAnswer(status = statusOf(isProtected, found != null), value = found)
    }

    override fun add(entry: KeychainEntry, value: ByteArray, isProtected: Boolean): Int {
        val status = statusOf(isProtected, isThere = true)
        if (status == ItemStatus.SUCCESS) placeOf(isProtected)[entry.account] = value.copyOf()
        return status
    }

    override fun update(entry: KeychainEntry, value: ByteArray, isProtected: Boolean): Int {
        val isThere = entry.account in placeOf(isProtected)
        return statusOf(isProtected, isThere).also { if (isThere) placeOf(isProtected)[entry.account] = value.copyOf() }
    }

    override fun delete(entry: KeychainEntry, isProtected: Boolean): Int {
        val removed = placeOf(isProtected).remove(entry.account)
        return statusOf(isProtected, isThere = removed != null)
    }

    private fun placeOf(isProtected: Boolean): MutableMap<String, ByteArray> = protected.takeIf { isProtected } ?: login

    private fun statusOf(isProtected: Boolean, isThere: Boolean): Int {
        val unsigned = ItemStatus.NO_ENTITLEMENT.takeIf { isProtected && !isSigned }
        val found = ItemStatus.SUCCESS.takeIf { isThere } ?: ItemStatus.NOT_FOUND
        return failure ?: unsigned ?: found
    }
}
