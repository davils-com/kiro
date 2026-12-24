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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.ui.core.focus.internal

internal object PageFields {
    private var isWatched: Boolean = false

    fun watch() {
        if (isWatched) return
        isWatched = true
        holdLastLines()
    }
}

@JsFun(
    """() => {
        const known = new WeakSet();
        const extend = (field) => {
            const text = field.firstChild;
            if (text instanceof Text && text.data.endsWith('\n')) text.appendData('\n');
        };
        const hold = (field) => {
            extend(field);
            new MutationObserver(() => extend(field)).observe(field, { childList: true });
        };
        const enter = (element) => {
            if (!(element instanceof Element)) return;
            const root = element.getRootNode();
            if (root instanceof ShadowRoot && !known.has(root)) {
                known.add(root);
                root.addEventListener('focusin', (event) => enter(event.composedPath()[0]), true);
            }
            if (known.has(element) || !element.classList.contains('compose-backing-field')) return;
            known.add(element);
            hold(element);
        };
        document.addEventListener('focusin', (event) => enter(event.composedPath()[0]), true);
        let active = document.activeElement;
        while (active?.shadowRoot?.activeElement) active = active.shadowRoot.activeElement;
        enter(active);
    }""",
)
private external fun holdLastLines()
