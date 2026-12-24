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

package com.davils.kiro.platform.web.drive.internal

internal object FrameScripts {
    fun isBrowser(): Boolean = hasDocument()

    fun host(): String = hostOrigin()

    fun create(
        security: String,
        onLoad: (Boolean) -> Unit,
        onMessage: (String?, String) -> Unit,
        onRefuse: (String) -> Unit,
    ): JsAny = createShell(security = security, onLoad = onLoad, onMessage = onMessage, onRefuse = onRefuse)

    fun element(shell: JsAny): JsAny = elementOf(shell)

    fun show(shell: JsAny, target: FrameTarget) {
        showPage(
            shell = shell,
            address = target.address,
            text = target.text,
            key = target.key,
            sandbox = target.sandbox,
            permissions = target.permissions,
            isTemporary = target.isTemporary,
        )
    }

    fun send(shell: JsAny, text: String, origin: String?) {
        sendMessage(shell = shell, text = text, origin = origin)
    }

    fun zoom(shell: JsAny, factor: Double) {
        zoomPage(shell, factor)
    }

    fun close(shell: JsAny) {
        closeShell(shell)
    }
}

@JsFun("""() => typeof document === 'object' && typeof document.createElement === 'function'""")
private external fun hasDocument(): Boolean

@JsFun("""() => String(globalThis.location && globalThis.location.origin)""")
private external fun hostOrigin(): String

@JsFun(
    """(security, onLoad, onMessage, onRefuse) => {
        const element = document.createElement('iframe');
        const style = { border: '0', background: '#fff', width: '100%', height: '100%' };
        Object.assign(element.style, style);
        element.srcdoc = '<!doctype html><meta http-equiv="Content-Security-Policy" content="' + security + '">';
        let target = null;
        let page = null;
        let key = null;
        let port = null;
        let factor = 1;
        const isText = (text) => typeof text === 'string' && text.length <= ${BridgeCall.LONGEST};
        const drop = () => {
            if (port) port.close();
            port = null;
            key = null;
        };
        const fit = () => {
            if (!page) return;
            page.title = element.title;
            page.style.transform = factor === 1 ? '' : 'scale(' + factor + ')';
            page.style.width = page.style.height = 100 / factor + '%';
        };
        const show = () => {
            drop();
            const body = element.contentDocument && element.contentDocument.body;
            if (!body || !target) return;
            const frame = body.ownerDocument.createElement('iframe');
            let loads = 0;
            frame.setAttribute('sandbox', target.sandbox);
            frame.setAttribute('allow', target.permissions);
            frame.credentialless = target.isTemporary;
            frame.setAttribute('referrerpolicy', 'strict-origin-when-cross-origin');
            Object.assign(frame.style, { position: 'absolute', border: '0', transformOrigin: '0 0' });
            frame.addEventListener('load', () => {
                if (frame !== page) return;
                loads += 1;
                if (loads > 1) drop();
                onLoad(loads === 1);
            });
            if (target.text === null) frame.src = target.address;
            if (target.text !== null) frame.srcdoc = target.text;
            page = frame;
            key = target.key;
            fit();
            body.replaceChildren(frame);
        };
        const join = (event) => {
            if (key === null || event.data.kiro !== key || event.ports.length !== 1) return;
            key = null;
            port = event.ports[0];
            port.onmessage = ({ data }) => { if (isText(data)) onMessage(null, data); };
        };
        const hear = (event) => {
            const isPage = page !== null && event.source !== null && event.source === page.contentWindow;
            if (!isPage || !event.data || !isText(event.data.kiro)) return;
            if (event.origin === 'null') return join(event);
            onMessage(event.origin, event.data.kiro);
        };
        element.addEventListener('load', () => {
            const inside = element.contentWindow;
            Object.assign(inside.document.body.style, { margin: '0', overflow: 'hidden' });
            inside.addEventListener('message', hear);
            inside.addEventListener('securitypolicyviolation', (event) => onRefuse(String(event.blockedURI)), true);
            show();
        });
        new MutationObserver(fit).observe(element, { attributes: true, attributeFilter: ['title'] });
        return {
            element,
            show: (wanted) => {
                target = wanted;
                show();
            },
            send: (text, origin) => {
                if (origin === null) return port && port.postMessage(text);
                if (page && page.contentWindow) page.contentWindow.postMessage({ kiro: text }, origin);
            },
            zoom: (wanted) => {
                factor = wanted;
                fit();
            },
            close: () => {
                target = null;
                page = null;
                drop();
                element.remove();
            },
        };
    }""",
)
private external fun createShell(
    security: String,
    onLoad: (Boolean) -> Unit,
    onMessage: (String?, String) -> Unit,
    onRefuse: (String) -> Unit,
): JsAny

@JsFun("""(shell) => shell.element""")
private external fun elementOf(shell: JsAny): JsAny

@JsFun(
    """(shell, address, text, key, sandbox, permissions, isTemporary) => {
        shell.show({ address, text, key, sandbox, permissions, isTemporary });
    }""",
)
private external fun showPage(
    shell: JsAny,
    address: String,
    text: String?,
    key: String?,
    sandbox: String,
    permissions: String,
    isTemporary: Boolean,
)

@JsFun("""(shell, text, origin) => { shell.send(text, origin); }""")
private external fun sendMessage(shell: JsAny, text: String, origin: String?)

@JsFun("""(shell, factor) => { shell.zoom(factor); }""")
private external fun zoomPage(shell: JsAny, factor: Double)

@JsFun("""(shell) => { shell.close(); }""")
private external fun closeShell(shell: JsAny)
