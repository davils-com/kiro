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

package com.davils.kiro.application.addon.secret.guard.internal

import kotlinx.coroutines.await
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsString
import kotlin.js.Promise

internal object BrowserKeys {
    suspend fun create(store: String): String = textOf(created(store))

    suspend fun placeOf(store: String, id: String): KeyPlace {
        val code = textOf(found(store, id))
        return KeyPlace.entries.first { place -> place.code == code }
    }

    suspend fun isPromoted(store: String, id: String): Boolean = textOf(moved(store, id)).isNotEmpty()

    suspend fun discard(store: String, id: String) {
        val _ = textOf(dropped(store, id))
    }

    suspend fun forget(store: String) {
        val _ = textOf(cleared(store))
    }

    suspend fun encrypt(store: String, id: String, text: String, context: String): String =
        textOf(sealed(store, id, text, context))

    suspend fun decrypt(store: String, id: String, sealed: String, context: String): String? =
        textOf(opened(store, id, sealed, context)).ifEmpty { null }

    private suspend fun textOf(promise: Promise<JsString>): String {
        val text: JsString = promise.await()
        return text.toString()
    }
}

@JsFun(
    """(store) => globalThis.crypto.subtle
        .generateKey({ name: 'AES-GCM', length: 256 }, false, ['encrypt', 'decrypt'])
        .then((key) => {
            const id = globalThis.crypto.randomUUID();
            return new Promise((done, failed) => {
                const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
                opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
                opening.onerror = () => failed(opening.error);
                opening.onsuccess = () => {
                    const change = opening.result.transaction('keys', 'readwrite');
                    change.objectStore('keys').put({ id, key }, 'next-' + id);
                    change.oncomplete = () => { opening.result.close(); done(id); };
                    change.onabort = () => { opening.result.close(); failed(change.error); };
                };
            });
        })""",
)
private external fun created(store: String): Promise<JsString>

@JsFun(
    """(store, id) => new Promise((done, failed) => {
        const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
        opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
        opening.onerror = () => failed(opening.error);
        opening.onsuccess = () => {
            const reading = opening.result.transaction('keys', 'readonly');
            const keys = reading.objectStore('keys');
            let place = '';
            for (const name of ['next', 'next-' + id, 'current']) {
                const asked = keys.get(name);
                asked.onsuccess = () => {
                    if (asked.result && asked.result.id === id) place = name === 'current' ? name : 'waiting';
                };
            }
            reading.oncomplete = () => { opening.result.close(); done(place); };
            reading.onabort = () => { opening.result.close(); failed(reading.error); };
        };
    })""",
)
private external fun found(store: String, id: String): Promise<JsString>

@JsFun(
    """(store, id) => new Promise((done, failed) => {
        const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
        opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
        opening.onerror = () => failed(opening.error);
        opening.onsuccess = () => {
            const change = opening.result.transaction('keys', 'readwrite');
            const keys = change.objectStore('keys');
            let place = '';
            for (const name of ['next', 'next-' + id, 'current']) {
                const asked = keys.get(name);
                asked.onsuccess = () => {
                    if (!asked.result || asked.result.id !== id) return;
                    place = 'current';
                    if (name === place) return;
                    keys.put(asked.result, place);
                    keys.delete(name);
                };
            }
            change.oncomplete = () => { opening.result.close(); done(place); };
            change.onabort = () => { opening.result.close(); failed(change.error); };
        };
    })""",
)
private external fun moved(store: String, id: String): Promise<JsString>

@JsFun(
    """(store, id) => new Promise((done, failed) => {
        const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
        opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
        opening.onerror = () => failed(opening.error);
        opening.onsuccess = () => {
            const change = opening.result.transaction('keys', 'readwrite');
            change.objectStore('keys').delete('next-' + id);
            change.oncomplete = () => { opening.result.close(); done(''); };
            change.onabort = () => { opening.result.close(); failed(change.error); };
        };
    })""",
)
private external fun dropped(store: String, id: String): Promise<JsString>

@JsFun(
    """(store) => new Promise((done, failed) => {
        const deleting = globalThis.indexedDB.deleteDatabase('kiro-keys-' + store);
        deleting.onsuccess = () => done('');
        deleting.onerror = () => failed(deleting.error);
    })""",
)
private external fun cleared(store: String): Promise<JsString>

@JsFun(
    """(store, id, text, context) => new Promise((done, failed) => {
        const bytes = (hex) => Uint8Array.from(hex.match(/../g) || [], (pair) => parseInt(pair, 16));
        const hex = (array) => Array.from(array, (byte) => byte.toString(16).padStart(2, '0')).join('');
        const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
        opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
        opening.onerror = () => failed(opening.error);
        opening.onsuccess = () => {
            const asked = opening.result.transaction('keys', 'readonly').objectStore('keys').getAll();
            asked.onerror = () => { opening.result.close(); failed(asked.error); };
            asked.onsuccess = () => {
                opening.result.close();
                const found = asked.result.find((entry) => entry.id === id);
                if (!found) { failed(new Error('The key is gone')); return; }
                const iv = globalThis.crypto.getRandomValues(new Uint8Array(12));
                globalThis.crypto.subtle
                    .encrypt({ name: 'AES-GCM', iv, additionalData: bytes(context) }, found.key, bytes(text))
                    .then((sealed) => done(hex(iv) + hex(new Uint8Array(sealed))), failed);
            };
        };
    })""",
)
private external fun sealed(store: String, id: String, text: String, context: String): Promise<JsString>

@JsFun(
    """(store, id, sealed, context) => new Promise((done, failed) => {
        const bytes = (hex) => Uint8Array.from(hex.match(/../g) || [], (pair) => parseInt(pair, 16));
        const hex = (array) => Array.from(array, (byte) => byte.toString(16).padStart(2, '0')).join('');
        const opening = globalThis.indexedDB.open('kiro-keys-' + store, 1);
        opening.onupgradeneeded = () => opening.result.createObjectStore('keys');
        opening.onerror = () => failed(opening.error);
        opening.onsuccess = () => {
            const asked = opening.result.transaction('keys', 'readonly').objectStore('keys').getAll();
            asked.onerror = () => { opening.result.close(); failed(asked.error); };
            asked.onsuccess = () => {
                opening.result.close();
                const found = asked.result.find((entry) => entry.id === id);
                if (!found) { failed(new Error('The key is gone')); return; }
                const all = bytes(sealed);
                globalThis.crypto.subtle
                    .decrypt(
                        { name: 'AES-GCM', iv: all.slice(0, 12), additionalData: bytes(context) },
                        found.key,
                        all.slice(12),
                    )
                    .then((opened) => done(hex(new Uint8Array(opened))), () => done(''));
            };
        };
    })""",
)
private external fun opened(store: String, id: String, sealed: String, context: String): Promise<JsString>
