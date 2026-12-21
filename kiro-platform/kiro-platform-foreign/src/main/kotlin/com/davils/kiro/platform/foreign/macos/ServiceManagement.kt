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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val SERVICE_MANAGEMENT: String =
    "/System/Library/Frameworks/ServiceManagement.framework/ServiceManagement"

private const val SECURITY: String = "/System/Library/Frameworks/Security.framework/Security"

private const val BUNDLE: String = ".app"

private const val DEFAULT_FLAGS: Int = 0

private const val SUCCESS: Int = 0

/**
 * [LoginItems] through `SMAppService` of ServiceManagement and the code signing of Security.
 *
 * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
 * @constructor Binds the functions; nothing is loaded before the first call.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class ServiceManagement(private val isNativeAllowed: Boolean = Foreign.isAllowed) : LoginItems {
    private val framework: SymbolLookup by lazy { Foreign.library(SERVICE_MANAGEMENT) }
    private val security: SymbolLookup by lazy { Foreign.library(SECURITY) }

    override fun bundle(): String? {
        if (!isNativeAllowed) return null
        val found = isolated {
            ObjectiveC.pooled {
                val bundle = ObjectiveC.ask(ObjectiveC.type("NSBundle"), "mainBundle")
                val path = ObjectiveC.text(ObjectiveC.ask(bundle, "bundlePath"))
                val id = ObjectiveC.text(ObjectiveC.ask(bundle, "bundleIdentifier"))
                path.takeIf { path?.endsWith(BUNDLE) == true && !id.isNullOrBlank() }
            }
        }
        return found.getOrNull()?.takeIf { isSigned() }
    }

    override fun status(): LoginItemStatus? {
        val answer = isolated { service()?.let { found -> ObjectiveC.number(found, "status") } }
        return answer.getOrNull()?.let(LoginItemStatus::of)
    }

    override fun register(): Boolean = sent("registerAndReturnError:")

    override fun unregister(): Boolean = sent("unregisterAndReturnError:")

    /**
     * Names the binding only.
     *
     * @return the binding as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ServiceManagement"

    private fun sent(message: String): Boolean {
        val answer = isolated {
            ObjectiveC.pooled { service()?.let { found -> ObjectiveC.flag(found, message, MemorySegment.NULL) } }
        }
        return answer.getOrNull() == true
    }

    private fun service(): MemorySegment? {
        if (!isNativeAllowed) return null
        val _ = framework
        val type = ObjectiveC.type("SMAppService").takeUnless(ObjectiveC::isNil)
        return type?.run { ObjectiveC.ask(this, "mainAppService").takeUnless(ObjectiveC::isNil) }
    }

    private fun isSigned(): Boolean {
        val checked = isolated {
            Arena.ofConfined().use { arena ->
                val reference = arena.allocate(ValueLayout.ADDRESS)
                val copied = Foreign.integer(securityOf("SecCodeCopySelf"), listOf(DEFAULT_FLAGS, reference))
                val code = reference.get(ValueLayout.ADDRESS, 0).takeIf { copied == SUCCESS }
                code?.takeUnless(ObjectiveC::isNil)?.let(::isValid) == true
            }
        }
        return checked.getOrNull() == true
    }

    private fun isValid(code: MemorySegment): Boolean {
        val arguments = listOf(code, DEFAULT_FLAGS, MemorySegment.NULL)
        val status = Foreign.integer(securityOf("SecCodeCheckValidity"), arguments)
        CoreFoundation.release(code)
        return status == SUCCESS
    }

    private fun securityOf(name: String): MemorySegment = security.find(name).orElseThrow()
}
