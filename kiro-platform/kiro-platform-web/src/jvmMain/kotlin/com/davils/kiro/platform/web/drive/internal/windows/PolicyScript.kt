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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.drive.internal.ContentSecurity
import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.policy.WebPolicy

private const val SCRIPT: String = """(() => {
  'use strict';
  const name = '__kiroGuard';
  const without = (names) => { for (const found of names) delete window[found]; };
  try {
    if (!window[name]) {
      const free = (method) => Function.prototype.call.bind(method);
      const create = free(Document.prototype.createElementNS);
      const rootOf = free(Object.getOwnPropertyDescriptor(Document.prototype, 'documentElement').get);
      const put = free(Node.prototype.appendChild);
      const take = free(Node.prototype.removeChild);
      const write = free(Element.prototype.setAttribute);
      const guard = () => {
        const page = 'http://www.w3.org/1999/xhtml';
        const head = create(document, page, 'head');
        const meta = create(document, page, 'meta');
        write(meta, 'http-equiv', 'Content-Security-Policy');
        write(meta, 'content', %policy%);
        put(head, meta);
        const place = rootOf(document) ?? document;
        put(place, head);
        take(place, head);
      };
      Object.defineProperty(window, name, { value: guard });
      without(%peers%);
    }
    const isOwn = location.protocol === 'kiro:' || globalThis.origin === 'kiro://app';
    if (!isOwn) window[name]();
  } catch {
    without(['WebSocket', 'WebTransport', 'Worker', 'SharedWorker', 'RTCPeerConnection', 'webkitRTCPeerConnection']);
  }
})();
"""

internal object PolicyScript {
    private const val PEERS: String = "['RTCPeerConnection', 'webkitRTCPeerConnection', 'WebTransport']"

    fun of(policy: WebPolicy): String {
        val peers = PEERS.takeUnless { policy.resources.isAnySecure } ?: "[]"
        val written = ScriptText.quoted(ContentSecurity(policy).guestOf())
        return SCRIPT.replace(oldValue = "%peers%", newValue = peers).replace(oldValue = "%policy%", newValue = written)
    }
}
