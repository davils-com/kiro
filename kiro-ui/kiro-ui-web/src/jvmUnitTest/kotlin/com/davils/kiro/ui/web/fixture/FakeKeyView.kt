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
import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewKeys
import kotlinx.coroutines.flow.MutableSharedFlow

internal class FakeKeyView(view: FakeView = FakeView()) :
    NativeView by view,
    ViewKeys {
    var kept: Set<ViewKey> = emptySet()
        private set

    override val presses: MutableSharedFlow<ViewKey> = MutableSharedFlow(extraBufferCapacity = 1)

    override fun keep(keys: Set<ViewKey>) {
        kept = keys
    }
}
