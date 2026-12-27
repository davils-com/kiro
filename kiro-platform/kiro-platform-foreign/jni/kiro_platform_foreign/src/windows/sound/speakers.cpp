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
#include "endpoints.h"
#include "kiro_platform_foreign_jni.h"
#include "speaker.h"

#include <vector>

using kiro::entered;
using kiro::Shelf;
using kiro::sound::Layout;
using kiro::sound::Speaker;

namespace {

constexpr jsize PARTS = 2;

std::shared_ptr<Speaker> speakerOf(jlong id) {
    return Shelf<Speaker>::all().get(id);
}

void place(JNIEnv* env, jobjectArray names, jsize index, const std::wstring& text) {
    auto* const name = kiro::javaFrom(env, text);
    env->SetObjectArrayElement(names, index, name);
    env->DeleteLocalRef(name);
}

std::optional<std::wstring> endpointFrom(JNIEnv* env, jstring endpoint) {
    return endpoint == nullptr ? std::nullopt : std::optional(kiro::wideFrom(env, endpoint));
}

}

JNIEXPORT jobjectArray JNICALL
Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_endpoints(JNIEnv* env, jobject /*self*/) {
    return entered(env, [&] {
        auto const found = kiro::sound::endpoints();
        auto* const type = env->FindClass("java/lang/String");
        auto* const names = env->NewObjectArray(static_cast<jsize>(found.size()) * PARTS, type, nullptr);
        for (jsize index = 0; const auto& endpoint : found) {
            place(env, names, index, endpoint.id);
            place(env, names, index + 1, endpoint.name);
            index += PARTS;
        }
        return names;
    });
}

JNIEXPORT jstring JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_usualEndpoint(JNIEnv* env,
                                                                                                     jobject /*self*/) {
    return entered(env, [&] {
        auto const found = kiro::sound::usualEndpoint();
        return found ? kiro::javaFrom(env, *found) : nullptr;
    });
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_open(JNIEnv* env, jobject /*self*/,
                                                                                          jstring endpoint, jint rate,
                                                                                          jint channels, jint places) {
    return entered(env, [&] {
        auto const wanted = endpointFrom(env, endpoint);
        Layout const layout{
            .rate = static_cast<DWORD>(rate),
            .channels = static_cast<WORD>(channels),
            .places = static_cast<DWORD>(places),
        };
        return jlong{Shelf<Speaker>::all().put(std::make_shared<Speaker>(wanted, layout))};
    });
}

JNIEXPORT jint JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_size(JNIEnv* env, jobject /*self*/,
                                                                                         jlong speaker) {
    return entered(env, [&] { return static_cast<jint>(speakerOf(speaker)->size()); });
}

JNIEXPORT jint JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_waiting(JNIEnv* env,
                                                                                            jobject /*self*/,
                                                                                            jlong speaker) {
    return entered(env, [&] { return static_cast<jint>(speakerOf(speaker)->waiting()); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_put(JNIEnv* env, jobject /*self*/,
                                                                                        jlong speaker,
                                                                                        jfloatArray samples, jint start,
                                                                                        jint count) {
    entered(env, [&] {
        kiro::must(count < 0 ? E_INVALIDARG : S_OK);
        std::vector<float> sound(static_cast<std::size_t>(count));
        env->GetFloatArrayRegion(samples, start, count, sound.data());
        if (env->ExceptionCheck() == JNI_FALSE) {
            speakerOf(speaker)->put(sound);
        }
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_start(JNIEnv* env, jobject /*self*/,
                                                                                          jlong speaker) {
    entered(env, [&] { speakerOf(speaker)->start(); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_stop(JNIEnv* env, jobject /*self*/,
                                                                                         jlong speaker) {
    entered(env, [&] { speakerOf(speaker)->stop(); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_reset(JNIEnv* env, jobject /*self*/,
                                                                                          jlong speaker) {
    entered(env, [&] { speakerOf(speaker)->discard(); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_SpeakerLibrary_close(JNIEnv* env, jobject /*self*/,
                                                                                          jlong speaker) {
    entered(env, [&] { static_cast<void>(Shelf<Speaker>::all().take(speaker)); });
}
