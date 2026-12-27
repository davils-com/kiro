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

package com.davils.kiro.ui.transfer.fixture

import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.ClipboardOwner
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.util.concurrent.CountDownLatch

internal class SlowClipboard : Clipboard("slow") {
    val begun: CountDownLatch = CountDownLatch(1)
    val gate: CountDownLatch = CountDownLatch(1)

    override fun setContents(contents: Transferable, owner: ClipboardOwner?) {
        val isSlow = contents.isDataFlavorSupported(DataFlavor.stringFlavor)
        if (isSlow) begun.countDown()
        if (isSlow) gate.await()
        super.setContents(contents, owner)
    }
}
