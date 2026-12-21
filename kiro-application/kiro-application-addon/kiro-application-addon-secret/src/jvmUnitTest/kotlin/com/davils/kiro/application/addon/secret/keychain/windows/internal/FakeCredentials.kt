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
package com.davils.kiro.application.addon.secret.keychain.windows.internal

internal class FakeCredentials(private val error: Int? = null, private val isBroken: Boolean = false) : Credentials {
    val kept: MutableMap<String, ByteArray> = mutableMapOf()

    override fun read(target: String): CredentialAnswer {
        check(!isBroken) { "There is no such library" }
        val found = kept[target]
        val missing = CredentialError.NOT_FOUND.takeIf { found == null }
        return CredentialAnswer(error = error ?: missing ?: CredentialError.NONE, value = found?.copyOf())
    }

    override fun write(target: String, user: String, value: ByteArray): Int {
        kept[target] = value.copyOf()
        return error ?: CredentialError.NONE
    }

    override fun delete(target: String): Int {
        val missing = CredentialError.NOT_FOUND.takeIf { kept.remove(target) == null }
        return error ?: missing ?: CredentialError.NONE
    }
}
