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

package com.davils.kiro.ui.window.application

internal class FakeTaskbar(private val isOffering: Boolean = true) : WindowTaskbar<String> {
    private val open = mutableListOf<String>()

    private var listener: ((String) -> Unit)? = null

    val progress: MutableMap<String, Int?> = mutableMapOf()

    val flashed: MutableList<String> = mutableListOf()

    val isWatched: Boolean get() = listener != null

    override val hasProgress: Boolean get() = isOffering

    override val hasAttention: Boolean get() = isOffering

    fun open(window: String) {
        open += window
        listener?.invoke(window)
    }

    override fun windows(): List<String> = open.toList()

    override fun onOpened(listener: ((String) -> Unit)?) {
        this.listener = listener
    }

    override fun showProgress(window: String, percent: Int?) {
        progress[window] = percent
    }

    override fun requestAttention(window: String) {
        flashed += window
    }
}
