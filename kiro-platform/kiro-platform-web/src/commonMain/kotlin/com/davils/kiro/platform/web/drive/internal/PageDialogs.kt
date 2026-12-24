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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class PageDialogs(private val scope: CoroutineScope, private val onShow: (WebDialog?) -> Unit) {
    private val shown = MutableStateFlow<WebDialog?>(null)
    private val asked = MutableStateFlow(0)
    private val silenced = MutableStateFlow(false)
    private val leaving = MutableStateFlow(false)

    fun ask(event: DriverEvent.Asked) {
        if (silenced.value || leaving.value || !scope.isActive) return refuse(event)
        val count = asked.getAndUpdate { number -> number + 1 }
        val open = MutableStateFlow(true)
        val dialog = WebDialog(
            kind = event.kind,
            origin = event.origin?.takeUnless { asking -> asking == WebOrigin.Text },
            text = PlainText.of(event.text),
            suggestion = PlainText.of(event.suggestion),
            isRepeated = count > 0,
            onSilence = { if (open.value) silenced.value = true },
        ) { answer ->
            if (open.compareAndSet(expect = true, update = false)) {
                show(null)
                val _ = isolated { event.onAnswer(answer) }
            }
        }
        dismiss()
        show(dialog)
        if (!scope.isActive) dialog.dismiss()
    }

    fun leave() {
        leaving.value = true
        dismiss()
    }

    fun stay() {
        leaving.value = false
    }

    fun renew() {
        leaving.value = false
        silenced.value = false
        asked.value = 0
        dismiss()
    }

    fun dismiss() {
        shown.value?.dismiss()
    }

    private fun show(dialog: WebDialog?) {
        shown.value = dialog
        onShow(dialog)
    }

    private fun refuse(event: DriverEvent.Asked) {
        val waiting = scope.launch { delay(pause) }
        val _ = waiting.invokeOnCompletion { val _ = isolated { event.onAnswer(null) } }
    }

    private companion object {
        val pause: Duration = 100.milliseconds
    }
}
