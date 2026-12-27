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

package com.davils.kiro.ui.transfer.clipboard.internal

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.content.internal.bytesOf
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import kotlinx.coroutines.await
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import kotlin.js.Promise

private const val SEPARATOR: String = ","

internal object BrowserClipboardPort : WebClipboardPort {
    private const val BYTE: Int = 0xFF

    private val failures: Map<String, ClipboardFailure> =
        mapOf("denied" to ClipboardFailure.Denied, "large" to ClipboardFailure.TooLarge)

    private var stopping: JsAny? = null

    override suspend fun types(): Outcome<Set<String>, ClipboardFailure> = answerOf(typesOnClipboard()).map { answer ->
        val types = partOf(answer, "types")
        types.split(SEPARATOR).toSet()
    }

    override suspend fun read(types: Set<String>): Outcome<Map<String, String>, ClipboardFailure> {
        val wanted = types.joinToString(SEPARATOR)
        return answerOf(readClipboard(wanted, Limits.MAX_IMAGE_PIXELS.toDouble())).map { answer ->
            types.associateWith { type -> partOf(answer, type) }
        }
    }

    override suspend fun write(parts: Map<String, String>): Outcome<Unit, ClipboardFailure> {
        val prepared = newParts()
        parts.forEach { [type, text] -> putPart(prepared, type, text) }
        return answerOf(writeClipboard(prepared)).map { }
    }

    override fun emptyLater() {
        forget()
        stopping = emptyOnReturn()
    }

    override fun forget() {
        stopping?.let(::stop)
        stopping = null
    }

    override fun decode(png: String): ImageBitmap? {
        val decoded = isolated { imageOf(bytesOf(png)) }
        return decoded.getOrNull()
    }

    override fun encode(image: ImageBitmap): String? {
        val encoded = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG) ?: return null
        val bytes = encoded.bytes
        return buildString(bytes.size) { bytes.forEach { byte -> append((byte.toInt() and BYTE).toChar()) } }
    }

    override fun toString(): String = "BrowserClipboardPort"

    private fun imageOf(bytes: ByteArray): ImageBitmap? {
        val codec = Codec.makeFromData(Data.makeFromBytes(bytes))
        if (codec.width.toLong() * codec.height.toLong() > Limits.MAX_IMAGE_PIXELS) return null
        return Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }

    private suspend fun answerOf(call: Promise<JsAny>): Outcome<JsAny, ClipboardFailure> {
        val answer = call.await()
        val failure = partOf(answer, "failure")
        if (failure.isEmpty()) return Outcome.Success(answer)
        return Outcome.Failure(failures[failure] ?: ClipboardFailure.Unavailable)
    }
}

@JsFun("(answer, name) => typeof answer[name] === 'string' ? answer[name] : ''")
private external fun partOf(answer: JsAny, name: String): String

@JsFun(
    """() => { const tries = ["focus", "pointerup", "keydown"]; const copies = ["copy", "cut"];
        const stop = () => { for (const name of tries) window.removeEventListener(name, empty, true);
        for (const name of copies) window.removeEventListener(name, stop, true); };
        const empty = (event) => { if (event.ctrlKey || event.metaKey) return;
        try { navigator.clipboard.writeText("").then(stop, () => {}); } catch (e) { stop(); } };
        for (const name of tries) window.addEventListener(name, empty, true);
        for (const name of copies) window.addEventListener(name, stop, true);
        return stop; }""",
)
private external fun emptyOnReturn(): JsAny

@JsFun("(stop) => stop()")
private external fun stop(stop: JsAny)

@JsFun("() => ({})")
private external fun newParts(): JsAny

@JsFun("(parts, type, text) => { parts[type] = text; }")
private external fun putPart(parts: JsAny, type: String, text: String)

@JsFun(
    """async () => { try { const clipboard = navigator.clipboard;
        if (!clipboard || !clipboard.read) return { failure: "missing" };
        const items = await clipboard.read(); const types = [];
        for (const item of items) types.push(...item.types);
        return { types: types.join(",") }; }
        catch (e) { return { failure: e && e.name === "NotAllowedError" ? "denied" : "failed" }; } }""",
)
private external fun typesOnClipboard(): Promise<JsAny>

@JsFun(
    """async (wanted, limit) => { try { const clipboard = navigator.clipboard;
        if (!clipboard || !clipboard.read) return { failure: "missing" };
        const answer = {}; const types = wanted.split(",");
        for (const item of await clipboard.read()) { for (const type of item.types) {
        if (!types.includes(type) || answer[type] !== undefined) continue;
        const blob = await item.getType(type); if (blob.size > limit) return { failure: "large" };
        if (!type.startsWith("image/")) { answer[type] = await blob.text(); continue; }
        const bytes = new Uint8Array(await blob.arrayBuffer()); let text = "";
        for (let index = 0; index < bytes.length; index += 4096) {
        text += String.fromCharCode.apply(null, bytes.subarray(index, index + 4096)); }
        answer[type] = text; } }
        return answer; }
        catch (e) { return { failure: e && e.name === "NotAllowedError" ? "denied" : "failed" }; } }""",
)
private external fun readClipboard(wanted: String, limit: Double): Promise<JsAny>

@JsFun(
    """async (parts) => { try { const clipboard = navigator.clipboard;
        if (!clipboard) return { failure: "missing" };
        if (!clipboard.write || typeof ClipboardItem === "undefined") {
        if (parts["text/plain"] === undefined) return { failure: "missing" };
        await clipboard.writeText(parts["text/plain"]); return {}; }
        const blobs = {};
        for (const type of Object.keys(parts)) { let part = parts[type];
        if (type.startsWith("image/")) { const bytes = new Uint8Array(part.length);
        for (let index = 0; index < part.length; index++) bytes[index] = part.charCodeAt(index);
        part = bytes; }
        blobs[type] = new Blob([part], { type: type }); }
        await clipboard.write([new ClipboardItem(blobs)]); return {}; }
        catch (e) { return { failure: e && e.name === "NotAllowedError" ? "denied" : "failed" }; } }""",
)
private external fun writeClipboard(parts: JsAny): Promise<JsAny>
