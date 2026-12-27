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

package com.davils.kiro.application.addon.autostart.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val OPT: String = "/opt/plant"

private const val MARKER: String = " --kiro-autostart"

private const val GROUP: String = "[Desktop Entry]"

private const val OURS: String = "Exec=/opt/plant --kiro-autostart"

private const val LABEL: String = "com.acme"

private const val HIDDEN: String = "Hidden=true"

private const val SHOWN: String = "Hidden=false"

private const val TOO_LONG: Int = 5_000

private fun turnedOff(vararg lines: String): Boolean =
    DesktopEntries.isTurnedOff(text = lines.joinToString(separator = "\n"))

class EscapingTest : FunSpec({
    test("a plain launcher is written to a desktop entry as it is") {
        DesktopEntries.exec("/opt/plant/bin/plant") shouldBe "/opt/plant/bin/plant$MARKER"
    }

    test("spaces, quotes, dollars, backticks, backslashes and percents are quoted and escaped in Exec") {
        DesktopEntries.exec("/opt/My App/plant") shouldBe """"/opt/My App/plant"$MARKER"""
        DesktopEntries.exec($$"""/opt/a"b/$x/`c`/d\e""") shouldBe $$""""/opt/a\"b/\$x/\`c\`/d\\e"$$MARKER"""
        DesktopEntries.exec("/opt/100%/plant") shouldBe "/opt/100%%/plant$MARKER"
        DesktopEntries.exec("/opt/it's/plant") shouldBe """"/opt/it's/plant"$MARKER"""
        val text = DesktopEntries.render(name = """A\B""", launcher = """/opt/d\e""").shouldNotBeNull()
        text shouldContain """Name=A\\B"""
        text shouldContain """Exec="/opt/d\\\\e"$MARKER"""
    }

    test("newlines, relative paths, Windows paths and equal signs never reach a desktop entry") {
        DesktopEntries.exec("/opt/plant\nX-Evil=1").shouldBeNull()
        DesktopEntries.exec("plant").shouldBeNull()
        DesktopEntries.exec("/opt/../plant").shouldBeNull()
        DesktopEntries.exec("""C:\plant.exe""").shouldBeNull()
        DesktopEntries.exec("/opt/a=b/plant").shouldBeNull()
        DesktopEntries.render(name = "Plant\nExec=/tmp/evil", launcher = OPT).shouldBeNull()
        DesktopEntries.render(name = "Plant", launcher = "$OPT\n").shouldBeNull()
    }

    test("an entry counts as turned off only with our marker and Hidden or the switch of GNOME") {
        turnedOff(GROUP, OURS, HIDDEN) shouldBe true
        turnedOff(GROUP, OURS, "X-GNOME-Autostart-enabled=false") shouldBe true
        turnedOff(GROUP, OURS, "# Hidden=true") shouldBe false
        turnedOff(GROUP, "Exec=/opt/old/plant$MARKER", HIDDEN) shouldBe true
        turnedOff(GROUP, "Exec=/tmp/evil", HIDDEN) shouldBe false
        turnedOff("[Other]", OURS, HIDDEN) shouldBe false
        turnedOff(GROUP, OURS, "[Action]", HIDDEN) shouldBe false
    }

    test("an entry counts as turned off only when every desktop reads it so") {
        turnedOff("# Written by a tool", "", GROUP, "Name[de]=Pflanze", OURS, HIDDEN, "") shouldBe true
        turnedOff(GROUP, OURS, HIDDEN, "[Other]", "A=b", GROUP, SHOWN) shouldBe false
        turnedOff(GROUP, OURS, HIDDEN, GROUP, SHOWN) shouldBe false
        turnedOff(GROUP, OURS, HIDDEN, SHOWN) shouldBe false
        turnedOff(GROUP, OURS, SHOWN, HIDDEN) shouldBe false
        turnedOff(GROUP, OURS, "# Note\r$HIDDEN") shouldBe false
        turnedOff(GROUP, OURS, "\u00A0$HIDDEN") shouldBe false
        turnedOff(GROUP, OURS, "$HIDDEN\u00A0") shouldBe false
        turnedOff(GROUP, OURS, "Hidden\u2003=true") shouldBe false
        turnedOff(GROUP, OURS, HIDDEN, "Name=\uFFFD") shouldBe false
        turnedOff(GROUP, OURS, HIDDEN, "no pair") shouldBe false
    }

    test("a property list escapes markup and refuses control characters") {
        val text = PropertyLists.render(label = LABEL, launcher = """/opt/<a> & "b" 'c'""").shouldNotBeNull()
        text shouldContain "<string>/opt/&lt;a&gt; &amp; &quot;b&quot; &apos;c&apos;</string>"
        text shouldNotContain "<a>"
        PropertyLists.render(label = LABEL, launcher = "/opt/a\nb").shouldBeNull()
        PropertyLists.render(label = "com\u0000acme", launcher = OPT).shouldBeNull()
        PropertyLists.render(label = LABEL, launcher = """C:\plant.exe""").shouldBeNull()
    }

    test("a bundle is started through open with the marker after --args") {
        PropertyLists.argumentsOf("/Applications/Plant.app") shouldBe
            listOf("/usr/bin/open", "/Applications/Plant.app", "--args", "--kiro-autostart")
        PropertyLists.argumentsOf(OPT) shouldBe listOf(OPT, "--kiro-autostart")
    }

    test("the Run key gets a quoted drive path and never a quote of the launcher") {
        RunCommands.of("""C:\Program Files\Plant\plant.exe""") shouldBe
            """"C:\Program Files\Plant\plant.exe"$MARKER"""
        RunCommands.of("""C:\Plant\a"b.exe""").shouldBeNull()
        RunCommands.of(OPT).shouldBeNull()
        RunCommands.of("""\\server\share\plant.exe""").shouldBeNull()
        RunCommands.of("""C:\Plant\..\plant.exe""").shouldBeNull()
    }

    test("a launcher is valid only absolute, normalized, bounded and printable") {
        Launchers.isValid(OPT) shouldBe true
        Launchers.isValid("""C:\Plant\plant.exe""") shouldBe true
        val refused = listOf(
            "",
            "plant",
            "/",
            "/opt//plant",
            "/opt/./plant",
            "/opt/../plant",
            "/opt/plant/",
            "C:plant",
            """C:\""",
            """C:\a/b""",
            "/opt/pla\tnt",
            "/" + "a".repeat(TOO_LONG),
        )
        refused.forEach { text -> Launchers.isValid(text) shouldBe false }
    }
})
