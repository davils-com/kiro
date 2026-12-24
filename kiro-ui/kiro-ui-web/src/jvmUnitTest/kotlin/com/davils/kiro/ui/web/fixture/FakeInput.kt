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

import com.davils.kiro.platform.web.view.ViewGesture
import com.davils.kiro.platform.web.view.ViewInput
import com.davils.kiro.platform.web.view.ViewPoint
import java.awt.event.KeyEvent

internal class FakeInput : ViewInput {
    val calls: MutableList<String> = mutableListOf()

    val points: MutableList<ViewPoint> = mutableListOf()

    override fun point(gesture: ViewGesture, at: ViewPoint, button: Int) {
        points += at
        calls += "$gesture $button"
    }

    override fun scroll(at: ViewPoint, across: Double, down: Double) {
        points += at
        calls += "scroll $across $down"
    }

    override fun type(event: KeyEvent): Boolean {
        calls += "type ${KeyEvent.getKeyText(event.keyCode)}"
        return true
    }

    override fun compose(text: String, cursor: Int) {
        calls += "compose $text $cursor"
    }

    override fun write(text: String) {
        calls += "write $text"
    }

    override fun focus(isFocused: Boolean) {
        calls += "focus $isFocused"
    }
}
