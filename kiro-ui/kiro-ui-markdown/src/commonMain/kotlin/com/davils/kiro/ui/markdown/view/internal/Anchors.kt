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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.markdown.internal.NameMap
import kotlinx.coroutines.yield

private const val BELOW: Float = 1_000_000f

internal class Anchors {
    private val near = NameMap<Anchor>()
    private var distant = NameMap<Anchor>()

    fun set(id: String, anchor: Anchor) {
        near[id] = anchor
    }

    fun remove(id: String, anchor: Anchor) {
        if (near[id] === anchor) near.remove(id)
    }

    fun setDistant(anchors: NameMap<Anchor>) {
        distant = anchors
    }

    fun removeDistant(anchors: NameMap<Anchor>) {
        if (distant === anchors) distant = NameMap()
    }

    suspend fun show(id: String): Boolean {
        val name = listOf(id, id.lowercase()).firstOrNull { known -> known in near || known in distant }
        val far = name?.let(distant::get)
        if (far != null) {
            far.show()
            yield()
        }
        name?.let(near::get)?.show()
        return name != null
    }

    companion object {
        const val FOOTNOTE: String = "footnote:"
        const val REFERENCE: String = "reference:"
    }
}

@Composable
internal fun Modifier.anchored(anchors: Anchors, ids: List<String>): Modifier {
    if (ids.isEmpty()) return this
    val requester = remember { BringIntoViewRequester() }
    DisposableEffect(anchors, ids) {
        val anchor = Anchor {
            requester.bringIntoView()
            requester.bringIntoView(Rect(left = 0f, top = 0f, right = 1f, bottom = BELOW))
        }
        ids.forEach { id -> anchors.set(id = id, anchor = anchor) }
        onDispose { ids.forEach { id -> anchors.remove(id = id, anchor = anchor) } }
    }
    return bringIntoViewRequester(requester)
}
