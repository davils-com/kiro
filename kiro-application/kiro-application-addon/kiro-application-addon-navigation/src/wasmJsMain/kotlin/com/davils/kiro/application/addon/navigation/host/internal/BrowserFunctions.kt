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

package com.davils.kiro.application.addon.navigation.host.internal

@JsFun("() => window.location.pathname + window.location.search")
internal external fun locationOf(): String

@JsFun(
    "() => { const state = window.history.state; " +
        "return state !== null && typeof state === 'object' && typeof state.kiroNavigation === 'number' " +
        "? state.kiroNavigation : -1; }",
)
internal external fun markerOf(): Int

@JsFun(
    "(marker, url) => { try { window.history.pushState({ kiroNavigation: marker }, '', url); " +
        "return window.history.state?.kiroNavigation === marker " +
        "&& window.location.href === new URL(url, document.baseURI).href; } catch { return false; } }",
)
internal external fun pushState(marker: Int, url: String): Boolean

@JsFun(
    "(marker, url) => { try { window.history.replaceState({ kiroNavigation: marker }, '', url); " +
        "return window.history.state?.kiroNavigation === marker " +
        "&& window.location.href === new URL(url, document.baseURI).href; } catch { return false; } }",
)
internal external fun replaceState(marker: Int, url: String): Boolean

@JsFun("(delta) => { try { window.history.go(delta); return true; } catch { return false; } }")
internal external fun goBy(delta: Int): Boolean

@JsFun("(text) => { document.title = text; }")
internal external fun setTitle(text: String)

@JsFun("(tag, direction) => { document.documentElement.lang = tag; document.documentElement.dir = direction; }")
internal external fun setLanguage(tag: String, direction: String)

@JsFun(
    "() => { const active = document.activeElement; " +
        "if (active !== null && active !== document.body) return; " +
        "const find = (root) => { for (const node of root.querySelectorAll('*')) { " +
        "const found = node.tagName === 'CANVAS' ? node : node.shadowRoot && find(node.shadowRoot); " +
        "if (found) return found; } return null; }; " +
        "const canvas = find(document); if (canvas !== null) canvas.focus({ preventScroll: true }); }",
)
internal external fun focusCanvas()

@JsFun(
    "(onPop) => { const listener = (event) => { const state = event.state; " +
        "onPop(state !== null && typeof state === 'object' && typeof state.kiroNavigation === 'number' " +
        "? state.kiroNavigation : -1); }; " +
        "window.addEventListener('popstate', listener); return listener; }",
)
internal external fun addPopListener(onPop: (Int) -> Unit): JsAny

@JsFun("(listener) => window.removeEventListener('popstate', listener)")
internal external fun removePopListener(listener: JsAny)

@JsFun("(url) => { window.open(url, '_blank', 'noopener'); }")
internal external fun openTab(url: String)
