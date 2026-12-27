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

package com.davils.kiro.ui.web.fixture

import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewCommand
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeView : NativeView {
    val calls: MutableList<String> = mutableListOf()
    val places: MutableList<List<ViewBounds>> = mutableListOf()
    val presses: MutableList<Long> = mutableListOf()

    override val focus: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val exits: MutableSharedFlow<Boolean> = MutableSharedFlow(extraBufferCapacity = 1)

    override fun attach(window: Long, isBelow: Boolean) {
        calls += "attach $window $isBelow"
    }

    override fun place(bounds: ViewBounds, clip: ViewBounds) {
        places += listOf(bounds, clip)
    }

    override fun reach(isOpen: Boolean) {
        calls += "reach $isOpen"
    }

    override fun replay(at: Long) {
        calls += "replay"
        presses += at
    }

    override fun edit(command: ViewCommand) {
        calls += "edit $command"
    }

    override fun focus(isFocused: Boolean) {
        calls += "focus $isFocused"
    }

    override fun detach() {
        calls += "detach"
    }
}
