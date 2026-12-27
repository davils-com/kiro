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

#include "base/java.h"
#include "base/shelf.h"
#include "kiro_platform_foreign_jni.h"
#include "transport.h"

#include <array>
#include <bit>

using kiro::entered;
using kiro::Listener;
using kiro::Shelf;
using kiro::wideFrom;
using kiro::sound::Keys;
using kiro::sound::Transport;

namespace {

std::vector<BYTE> bytesFrom(JNIEnv* env, jbyteArray array) {
    std::vector<BYTE> bytes(array == nullptr ? 0 : static_cast<std::size_t>(env->GetArrayLength(array)));
    if (!bytes.empty()) {
        env->GetByteArrayRegion(array, 0, static_cast<jsize>(bytes.size()), reinterpret_cast<jbyte*>(bytes.data()));
    }
    return bytes;
}

Keys keysOf(JNIEnv* env, jobject object) {
    auto const listener = std::make_shared<Listener>(env, object);
    auto* const pressed = listener->method(env, "pressed", "(I)V");
    auto* const placed = listener->method(env, "placed", "(J)V");
    return {
        .onPressed =
            [listener, pressed](std::int32_t button) {
                listener->tell([&](JNIEnv* own, jobject target) {
                    own->CallVoidMethodA(target, pressed, std::array{jvalue{.i = button}}.data());
                });
            },
        .onPlaced =
            [listener, placed](std::int64_t position) {
                listener->tell([&](JNIEnv* own, jobject target) {
                    own->CallVoidMethodA(target, placed, std::array{jvalue{.j = position}}.data());
                });
            },
    };
}

}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_open(JNIEnv* env,
                                                                                            jobject /*self*/,
                                                                                            jlong window, jstring app,
                                                                                            jobject listener) {
    return entered(env, [&] {
        auto const transport =
            std::make_shared<Transport>(std::bit_cast<HWND>(window), wideFrom(env, app), keysOf(env, listener));
        return jlong{Shelf<Transport>::all().put(transport)};
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_enable(
    JNIEnv* env, jobject /*self*/, jlong transport, jboolean isPlaying, jboolean hasNext, jboolean hasPrevious,
    jdouble speed) {
    entered(env, [&] {
        Shelf<Transport>::all().get(transport)->enable({
            .isPlaying = isPlaying != JNI_FALSE,
            .hasNext = hasNext != JNI_FALSE,
            .hasPrevious = hasPrevious != JNI_FALSE,
            .speed = speed,
        });
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_describe(
    JNIEnv* env, jobject /*self*/, jlong transport, jstring title, jstring artist, jstring album, jbyteArray cover) {
    entered(env, [&] {
        Shelf<Transport>::all().get(transport)->describe({
            .title = wideFrom(env, title),
            .artist = wideFrom(env, artist),
            .album = wideFrom(env, album),
            .cover = bytesFrom(env, cover),
        });
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_clear(JNIEnv* env,
                                                                                            jobject /*self*/,
                                                                                            jlong transport) {
    entered(env, [&] { Shelf<Transport>::all().get(transport)->clear(); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_place(
    JNIEnv* env, jobject /*self*/, jlong transport, jlong length, jlong position) {
    entered(env, [&] { Shelf<Transport>::all().get(transport)->place(length, position); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_TransportLibrary_close(JNIEnv* env,
                                                                                            jobject /*self*/,
                                                                                            jlong transport) {
    entered(env, [&] { static_cast<void>(Shelf<Transport>::all().take(transport)); });
}
