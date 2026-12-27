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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.nativeKeyCode
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewKeys
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.ui.core.focus.HostKey
import com.davils.kiro.ui.core.focus.HostKeys
import com.davils.kiro.ui.core.focus.LocalHostKeys
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val LARGEST: Int = 256

@Composable
internal fun PageHostKeys(view: NativeView) {
    val host = LocalHostKeys.current
    val page = view as? ViewKeys
    LaunchedEffect(host, page) {
        if (host != null && page != null) share(host, page)
    }
}

private suspend fun share(host: HostKeys, page: ViewKeys) {
    try {
        coroutineScope {
            val _ = launch(start = CoroutineStart.UNDISPATCHED) {
                page.presses.collect { key -> val _ = host.press(hostKeyOf(key)) }
            }
            host.keys.collect { keys -> page.keep(keys.take(LARGEST).mapTo(mutableSetOf(), ::viewKeyOf)) }
        }
    } finally {
        page.keep(emptySet())
    }
}

private fun viewKeyOf(key: HostKey): ViewKey = ViewKey(
    code = key.key.nativeKeyCode,
    modifiers = setOfNotNull(
        ViewModifier.Control.takeIf { key.isControlHeld },
        ViewModifier.Alt.takeIf { key.isAltHeld },
        ViewModifier.Shift.takeIf { key.isShiftHeld },
        ViewModifier.Meta.takeIf { key.isMetaHeld },
    ),
)

private fun hostKeyOf(key: ViewKey): HostKey = HostKey(
    key = Key(key.code),
    isControlHeld = ViewModifier.Control in key.modifiers,
    isAltHeld = ViewModifier.Alt in key.modifiers,
    isShiftHeld = ViewModifier.Shift in key.modifiers,
    isMetaHeld = ViewModifier.Meta in key.modifiers,
)
