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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.PageDialogs
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import kotlinx.coroutines.CoroutineScope

internal class Questions(scope: CoroutineScope) {
    private val shown = mutableListOf<WebDialog?>()

    val answers: MutableList<String?> = mutableListOf()

    val dialogs: PageDialogs = PageDialogs(scope = scope, onShow = shown::add)

    val dialog: WebDialog? get() = shown.lastOrNull()

    fun ask(text: String = "Name?") {
        dialogs.ask(
            DriverEvent.Asked(
                kind = WebDialogKind.Input,
                origin = WebOrigin.Application,
                text = text,
                suggestion = SUGGESTED,
                onAnswer = answers::add,
            ),
        )
    }

    companion object {
        const val SUGGESTED: String = "me"
    }
}
