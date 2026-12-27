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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.kiro.platform.audio.fixture.FakeSessionBus
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusReader
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.flow.flowOf
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.seconds

private const val CHANGED: String = "PropertiesChanged"

private const val METADATA: String = "Metadata"

private const val STATUS: String = "PlaybackStatus"

private const val IDENTITY: String = "Identity"

private const val TRACK: String = "mpris:trackid"

private const val COVER: String = "mpris:artUrl"

private const val TITLE: String = "xesam:title"

private const val PLACE: String = "SetPosition"

private const val SEEK: String = "Seek"

private const val APP: String = "Kiro"

private const val INVALID: String = "org.freedesktop.DBus.Error.InvalidArgs"

private const val UNKNOWN_METHOD: String = "org.freedesktop.DBus.Error.UnknownMethod"

private const val TAKEN: Int = 3

private val Within: Duration = 10.seconds

private val Start: Duration = 10.seconds

private val Place: Duration = 20.seconds

private val End: Duration = 60.seconds

private val Song: NowPlaying = NowPlaying(title = "Rain", artist = "Ada", album = "Weather", length = End)

private val Held: SessionState = SessionState(now = Song, position = Start)

private suspend fun served(state: SessionState = Held, test: suspend FakeSessionBus.() -> Unit) {
    FakeSessionBus(state).serve {
        eventually(Within) { signals(CHANGED) shouldHaveSize 1 }
        test()
    }
}

private suspend fun FakeSessionBus.metadata(): Map<*, *> {
    val found = properties()[METADATA] as? Map<*, *>
    return found.shouldNotBeNull()
}

private suspend fun FakeSessionBus.step(by: Duration) {
    val answer = player(SEEK) { long(by.inWholeMicroseconds) }
    answer.shouldBeDone()
}

private fun DbusMessage?.shouldBeDone() {
    val answer = shouldNotBeNull()
    answer.errorName.shouldBeNull()
}

private fun DbusMessage?.shouldBeRefused(name: String) {
    val answer = shouldNotBeNull()
    answer.errorName shouldBe name
}

private fun DbusMessage?.reading(): DbusReader {
    val answer = shouldNotBeNull()
    return answer.reader()
}

class MprisControlsTest : FunSpec({
    test("a player asks for a name of its own") {
        served {
            names.single() shouldStartWith "org.mpris.MediaPlayer2.kiro.instance"
        }
    }

    test("a player tells what it plays") {
        served {
            val metadata = metadata()
            metadata[TITLE] shouldBe "Rain"
            metadata["xesam:artist"] shouldBe listOf("Ada")
            metadata["xesam:album"] shouldBe "Weather"
            metadata["mpris:length"] shouldBe End.inWholeMicroseconds
            "${metadata[TRACK]}" shouldStartWith "/org/mpris/MediaPlayer2/Track/"
            val properties = properties()
            properties[STATUS] shouldBe "Paused"
            properties["Position"] shouldBe Start.inWholeMicroseconds
            properties["CanSeek"] shouldBe true
            properties["CanGoNext"] shouldBe false
        }
    }

    test("an application tells its name") {
        served {
            val properties = properties(Mpris.ROOT)
            properties[IDENTITY] shouldBe APP
            properties["CanQuit"] shouldBe false
        }
    }

    test("a player without a sound stands still") {
        served(SessionState()) {
            properties()[STATUS] shouldBe "Stopped"
            metadata() shouldBe mapOf(TRACK to Mpris.NO_TRACK)
            player("Play").shouldBeDone()
            step(1.seconds)
            commands.shouldBeEmpty()
        }
    }

    test("a change is told, and a jump beside it") {
        served {
            states.value = SessionState(now = Song.copy(title = "Snow"), isPlaying = true, position = Place)
            eventually(Within) { signals(CHANGED) shouldHaveSize 2 }
            eventually(Within) { signals("Seeked") shouldHaveSize 1 }
            val seeked = signals("Seeked").single()
            val place = seeked.reading()
            place.long().microseconds.inWholeSeconds shouldBe Place.inWholeSeconds
            properties()[STATUS] shouldBe "Playing"
            metadata()[TITLE] shouldBe "Snow"
        }
    }

    test("every key is passed on") {
        served(Held.copy(hasNext = true, hasPrevious = true)) {
            listOf("Play", "Pause", "PlayPause", "Stop", "Next", "Previous").forEach { member ->
                player(member).shouldBeDone()
            }
            commands.shouldContainExactly(
                MediaCommand.Play,
                MediaCommand.Pause,
                MediaCommand.Toggle,
                MediaCommand.Stop,
                MediaCommand.Next,
                MediaCommand.Previous,
            )
        }
    }

    test("a key that leads nowhere is not passed on") {
        served {
            listOf("Next", "Previous", "OpenUri").forEach { member -> player(member).shouldBeDone() }
            commands.shouldBeEmpty()
        }
    }

    test("a step stays inside the sound") {
        served {
            step(Start)
            step(-Place)
            step(End)
            commands.shouldContainExactly(
                MediaCommand.Seek(Start * 2),
                MediaCommand.Seek(Duration.ZERO),
                MediaCommand.Seek(End),
            )
        }
    }

    test("a step beyond the end goes to the next sound") {
        served(Held.copy(hasNext = true)) {
            step(End)
            commands.shouldContainExactly(MediaCommand.Next)
        }
    }

    test("a place is taken only for the sound that is heard") {
        served {
            val track = "${metadata()[TRACK]}"
            val places = listOf(track to Place, track to End * 2, track to -Place, Mpris.NO_TRACK to Place)
            places.forEach { [named, place] ->
                val answer = player(PLACE) {
                    string(named)
                    long(place.inWholeMicroseconds)
                }
                answer.shouldBeDone()
            }
            commands.shouldContainExactly(MediaCommand.Seek(Place))
        }
    }

    test("a call that says too little is refused") {
        served {
            player(PLACE).shouldBeRefused(INVALID)
            val answer = call(interfaceName = Mpris.PROPERTIES, member = "GetAll") { string("org.example") }
            answer.shouldBeRefused(INVALID)
            commands.shouldBeEmpty()
        }
    }

    test("a call nobody knows is refused") {
        served {
            player("Dance").shouldBeRefused(UNKNOWN_METHOD)
            call(interfaceName = "org.example", member = "Play").shouldBeRefused(UNKNOWN_METHOD)
            val elsewhere = call(interfaceName = Mpris.PLAYER, member = "Play", path = "/elsewhere")
            elsewhere.shouldBeRefused(UNKNOWN_METHOD)
            commands.shouldBeEmpty()
        }
    }

    test("a single property is told, an unknown one and a change are refused") {
        served {
            val asking = listOf("Get" to IDENTITY, "Get" to "Colour", "Set" to IDENTITY)
            val [known, unknown, changed] = asking.map { [member, name] ->
                call(interfaceName = Mpris.PROPERTIES, member = member) {
                    string(Mpris.ROOT)
                    string(name)
                }
            }
            known.reading().value() shouldBe APP
            unknown.shouldBeRefused("org.freedesktop.DBus.Error.UnknownProperty")
            changed.shouldBeRefused("org.freedesktop.DBus.Error.PropertyReadOnly")
        }
    }

    test("an application is neither raised nor ended from outside") {
        served {
            listOf("Raise", "Quit").forEach { member ->
                call(interfaceName = Mpris.ROOT, member = member).shouldBeDone()
            }
            commands.shouldBeEmpty()
        }
    }

    test("a player describes itself and answers a ping") {
        served {
            val answer = call(interfaceName = Mpris.INTROSPECTABLE, member = "Introspect")
            val description = answer.reading().string()
            description shouldContain """<method name="SetPosition"><arg type="o" direction="in"/>"""
            description shouldContain """<property name="Metadata" type="a{sv}" access="read"/>"""
            call(interfaceName = Mpris.PEER, member = "Ping", path = "/").shouldBeDone()
        }
    }

    test("a cover lies in a file for as long as it is shown") {
        val cover = AudioCover(type = "image/png", bytes = ByteString(1, 2))
        served(Held.copy(now = Song.copy(cover = cover))) {
            "${metadata()[COVER]}" shouldStartWith "file:///"
            states.value = Held
            eventually(Within) { signals(CHANGED) shouldHaveSize 2 }
            metadata()[COVER].shouldBeNull()
        }
    }

    test("a bus that gives the name to someone else, or to nobody, shows nothing") {
        listOf(TAKEN, null).forEach { answer ->
            val bus = FakeSessionBus(state = Held, answer = answer)
            bus.serve { eventually(Within) { outcomes.shouldContainExactly(false) } }
        }
    }

    test("a player comes back with what it plays now after its connection ended") {
        served {
            drop()
            states.value = Held.copy(now = Song.copy(title = "Snow"))
            eventually(Within) { names shouldHaveSize 2 }
            names.distinct() shouldHaveSize 1
            eventually(Within) { metadata()[TITLE] shouldBe "Snow" }
            player("Play").shouldBeDone()
            commands.shouldContainExactly(MediaCommand.Play)
            outcomes.shouldBeEmpty()
        }
    }

    test("a player whose bus stays away ends") {
        served {
            isGone = true
            drop()
            eventually(Within) { outcomes.shouldContainExactly(true) }
        }
    }

    test("a system without a bus shows nothing") {
        val controls = MprisControls(environment = { null })
        controls.present(app = FakeSessionBus.App, states = flowOf(Held), onCommand = {}) shouldBe false
    }
})
