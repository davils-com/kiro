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

@file:OptIn(ExperimentalWasmJsInterop::class, DavilsInternal::class)

package com.davils.kiro.application.addon.system.internal

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.await
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise

private const val MAX_LANGUAGES: Int = 16

@DavilsPlatformBinding
internal object WindowPage : BrowserPage {
    override val isPresent: Boolean get() = isWindow()

    override val hasLifecycle: Boolean get() = isLifecycle()

    override val hasNetwork: Boolean get() = isNetwork()

    override val hasWakeLock: Boolean get() = isWakeLock()

    override fun listen(target: PageTarget, event: String, listener: (isKept: Boolean) -> Unit): AutoCloseable? {
        val name = target.name.lowercase()
        val handle = listened(name, event, listener) ?: return null
        return AutoCloseable { unlistened(name, event, handle) }
    }

    override fun isOnline(): Boolean? {
        val text = onlineOf()
        return text.takeIf(String::isNotEmpty)?.let { found -> found == "true" }
    }

    override fun connectionType(): String? = connectionTypeOf().ifEmpty { null }

    override fun languages(): List<String> {
        val named = languagesOf().split(',')
        return named.filter(String::isNotEmpty).take(MAX_LANGUAGES)
    }

    override fun timeZone(): String? = timeZoneOf().ifEmpty { null }

    override suspend fun wakeLock(): AutoCloseable? {
        val request = requestWakeLock() ?: return null
        val sentinel = runCatching { request.await<JsAny?>() }.getOrNull()
        return sentinel?.let { found -> AutoCloseable { releaseWakeLock(found) } }
    }

    override fun toString(): String = "WindowPage"
}

@JsFun("() => typeof globalThis.window !== 'undefined' && typeof globalThis.document !== 'undefined'")
private external fun isWindow(): Boolean

@JsFun("() => typeof globalThis.document !== 'undefined' && 'onfreeze' in globalThis.document")
private external fun isLifecycle(): Boolean

@JsFun("() => typeof globalThis.navigator !== 'undefined' && typeof globalThis.navigator.onLine === 'boolean'")
private external fun isNetwork(): Boolean

@JsFun("() => typeof globalThis.navigator !== 'undefined' && !!globalThis.navigator.wakeLock")
private external fun isWakeLock(): Boolean

@JsFun(
    """(target, event, listener) => {
        const found = target === 'window' ? globalThis
            : target === 'document' ? globalThis.document
            : (globalThis.navigator && globalThis.navigator.connection);
        if (!found || typeof found.addEventListener !== 'function') return null;
        const handle = (event) => listener(!!event && event.persisted === true);
        found.addEventListener(event, handle);
        return handle;
    }""",
)
private external fun listened(target: String, event: String, listener: (Boolean) -> Unit): JsAny?

@JsFun(
    """(target, event, handle) => {
        const found = target === 'window' ? globalThis
            : target === 'document' ? globalThis.document
            : (globalThis.navigator && globalThis.navigator.connection);
        if (found && typeof found.removeEventListener === 'function') found.removeEventListener(event, handle);
    }""",
)
private external fun unlistened(target: String, event: String, handle: JsAny)

@JsFun("() => (typeof globalThis.navigator === 'undefined' ? '' : String(globalThis.navigator.onLine))")
private external fun onlineOf(): String

@JsFun(
    "() => (globalThis.navigator && globalThis.navigator.connection && globalThis.navigator.connection.type) || ''",
)
private external fun connectionTypeOf(): String

@JsFun(
    "() => typeof globalThis.navigator === 'undefined' ? '' : " +
        "(globalThis.navigator.languages || [globalThis.navigator.language || '']).join(',')",
)
private external fun languagesOf(): String

@JsFun("() => { try { return Intl.DateTimeFormat().resolvedOptions().timeZone || ''; } catch (e) { return ''; } }")
private external fun timeZoneOf(): String

@JsFun(
    "() => (globalThis.navigator && globalThis.navigator.wakeLock) " +
        "? globalThis.navigator.wakeLock.request('screen') : null",
)
private external fun requestWakeLock(): Promise<JsAny?>?

@JsFun("(sentinel) => { sentinel.release(); }")
private external fun releaseWakeLock(sentinel: JsAny)
