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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class PageDialogs(private val scope: CoroutineScope, private val onShow: (WebDialog?) -> Unit) {
    private val shown = MutableStateFlow<WebDialog?>(null)
    private val asked = MutableStateFlow(emptyList<String>())
    private val silenced = MutableStateFlow(emptyList<String>())
    private val leaving = MutableStateFlow(false)
    private val asking = MutableStateFlow("")

    fun ask(event: DriverEvent.Asked) {
        val page = asking.value
        if (page in silenced.value || leaving.value || !scope.isActive) return refuse(event)
        val before = asked.getAndUpdate { pages -> pages.with(page) }
        val open = MutableStateFlow(true)
        val dialog = WebDialog(
            kind = event.kind,
            origin = event.origin?.takeUnless { origin -> origin == WebOrigin.Text },
            text = PlainText.of(event.text),
            suggestion = PlainText.of(event.suggestion),
            isRepeated = page in before,
            onSilence = { if (open.value) silenced.update { pages -> pages.with(page) } },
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

    fun arrive(page: String) {
        dismiss()
        if (leaving.value) forget()
        leaving.value = false
        asking.value = page
    }

    fun renew() {
        dismiss()
        forget()
        leaving.value = false
    }

    fun dismiss() {
        shown.value?.dismiss()
    }

    private fun forget() {
        silenced.value = emptyList()
        asked.value = emptyList()
    }

    private fun List<String>.with(page: String): List<String> = (this - page + page).takeLast(PAGES)

    private fun show(dialog: WebDialog?) {
        shown.value = dialog
        onShow(dialog)
    }

    private fun refuse(event: DriverEvent.Asked) {
        val waiting = scope.launch { delay(pause) }
        val _ = waiting.invokeOnCompletion { val _ = isolated { event.onAnswer(null) } }
    }

    private companion object {
        const val PAGES: Int = 64
        val pause: Duration = 100.milliseconds
    }
}
