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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.OriginRule
import com.davils.kiro.platform.web.policy.OriginRules

private const val SCRIPT: String = """(() => {
  'use strict';
  const here = %here%;
  const exact = %exact%;
  const wide = %wide%;
  Object.defineProperty(globalThis, '%name%', { value: here });
  const isBelow = ([start, end]) => here.startsWith(start) && here.endsWith(end) && here.length > start.length + end.length;
  if (globalThis.kiro || !exact.includes(here) && !wide.some(isBelow)) return;
  const waiting = new Map();
  const listeners = new Map();
  let last = crypto.getRandomValues(new Uint32Array(1))[0] * 2 ** 20;
  const receive = (written) => {
    const first = written.indexOf('\n');
    const second = written.indexOf('\n', first + 1);
    const kind = written.slice(0, first);
    const id = written.slice(first + 1, second);
    const text = written.slice(second + 1);
    if (kind === 't') {
      for (const listener of [...(listeners.get(id) ?? [])]) listener(text);
      return;
    }
    const call = waiting.get(id);
    if (!call) return;
    waiting.delete(id);
    if (kind === 'a') call.resolve(text);
    if (kind === 'f') call.reject(new Error(text));
  };
  const send = (%connect%)(receive);
  const post = (written) => {
    if (written.length > %longest%) throw new RangeError('The message is too long');
    send(written.toWellFormed?.() ?? written);
  };
  const kiro = Object.freeze({
    ask: (name, text = '') => new Promise((resolve, reject) => {
      last += 1;
      post(last + '\n' + name + '\n' + text);
      waiting.set(String(last), { resolve, reject });
    }),
    tell: (name, text = '') => post('\n' + name + '\n' + text),
    on: (name, listener) => {
      const heard = listeners.get(name) ?? new Set();
      listeners.set(name, heard.add(listener));
      return () => { heard.delete(listener); };
    },
  });
  Object.defineProperty(globalThis, 'kiro', { value: kiro });
})();"""

internal object BridgeScript {
    fun of(rules: OriginRules, connect: String, here: String = ScriptText.HERE): String {
        val values = mapOf(
            "%here%" to here,
            "%name%" to ScriptText.NAME,
            "%exact%" to exact(rules.rules),
            "%wide%" to wide(rules.rules),
            "%connect%" to connect,
            "%longest%" to BridgeCall.LONGEST.toString(),
        )
        return values.entries.fold(SCRIPT) { script, [name, value] ->
            script.replace(oldValue = name, newValue = value)
        }
    }

    private fun exact(rules: List<OriginRule>): String {
        val named = rules.filterNot(OriginRule::isWide).map(OriginRule::toString) + WebOrigin.Application.toString()
        return named.joinToString(prefix = "[", postfix = "]", transform = ScriptText::quoted)
    }

    private fun wide(rules: List<OriginRule>): String =
        rules.filter(OriginRule::isWide).joinToString(prefix = "[", postfix = "]") { rule ->
            val end = ".${rule.host}" + rule.port?.let { port -> ":$port" }.orEmpty()
            "[${ScriptText.quoted("${rule.scheme}://")}, ${ScriptText.quoted(end)}]"
        }
}
