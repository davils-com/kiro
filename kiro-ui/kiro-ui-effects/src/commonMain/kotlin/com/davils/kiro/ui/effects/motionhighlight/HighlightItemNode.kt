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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.ui.Modifier

internal class HighlightItemNode(private var tracker: HighlightTracker, private var index: Int) : Modifier.Node() {
    override fun onAttach() {
        tracker.enter(index)
    }

    override fun onDetach() {
        tracker.leave(index)
    }

    fun follow(tracker: HighlightTracker, index: Int) {
        if (tracker === this.tracker && index == this.index) return
        tracker.enter(index)
        this.tracker.leave(this.index)
        this.tracker = tracker
        this.index = index
    }
}
