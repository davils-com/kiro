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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.BridgeCall
import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup

internal object GtkRelay {
    const val CONNECT: String = """(receive) => {
    const { CustomEvent, MouseEvent } = globalThis;
    const line = document.createElement('i');
    const join = () => document.dispatchEvent(new MouseEvent('kiro:join', { relatedTarget: line }));
    Object.defineProperty(globalThis, '${RemoteSetup.RECEIVE}', { value: receive });
    document.addEventListener('kiro:wait', join, { once: true });
    join();
    return (text) => line.dispatchEvent(new CustomEvent('kiro:call', { detail: text }));
  }"""

    const val SCRIPT: String = """(() => {
  'use strict';
  const here = ${ScriptText.HERE};
  const lines = globalThis.kiroLines = [];
  const pass = ({ detail }) => {
    const isText = typeof detail === 'string' && detail.length <= ${BridgeCall.LONGEST};
    if (isText) webkit.messageHandlers.kiro.postMessage(here + '\n' + detail);
  };
  document.addEventListener('kiro:join', ({ relatedTarget }) => {
    if (lines.length > 0 || !relatedTarget) return;
    lines.push(relatedTarget);
    relatedTarget.addEventListener('kiro:call', pass);
  });
  document.dispatchEvent(new Event('kiro:wait'));
})();"""
}
