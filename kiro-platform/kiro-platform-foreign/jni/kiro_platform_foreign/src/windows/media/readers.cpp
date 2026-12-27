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
#include "bytes.h"
#include "kiro_platform_foreign_jni.h"
#include "reader.h"

#include <array>

using kiro::entered;
using kiro::Listener;
using kiro::Shelf;
using kiro::media::ByteStream;
using kiro::media::Kind;
using kiro::media::Reader;
using kiro::media::Reading;
using kiro::media::Sample;

namespace {

constexpr jint NONE = -1;
constexpr DWORD OVER = MF_SOURCE_READERF_ENDOFSTREAM;
constexpr DWORD BROKEN = MF_SOURCE_READERF_ERROR;

std::shared_ptr<Reader> readerOf(jlong id) {
    return Shelf<Reader>::all().get(id);
}

Reading readingOf(JNIEnv* env, jobject object) {
    auto const listener = std::make_shared<Listener>(env, object);
    auto* const read = listener->method(env, "read", "(JLjava/nio/ByteBuffer;)I");
    return [listener, read](std::int64_t at, std::span<BYTE> into) {
        jint const count = listener->ask(NONE, [&](JNIEnv* own, jobject target) {
            auto* const buffer = own->NewDirectByteBuffer(into.data(), static_cast<jlong>(into.size()));
            std::array const arguments{jvalue{.j = at}, jvalue{.l = buffer}};
            return buffer == nullptr ? NONE : own->CallIntMethodA(target, read, arguments.data());
        });
        return std::int64_t{count};
    };
}

template <std::size_t Size> jintArray numbersFrom(JNIEnv* env, const std::array<jint, Size>& numbers) {
    auto* const array = env->NewIntArray(Size);
    if (array != nullptr) {
        env->SetIntArrayRegion(array, 0, Size, numbers.data());
    }
    return array;
}

jint numberOf(UINT32 value) {
    return static_cast<jint>(value);
}

}

JNIEXPORT jboolean JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_isReady(JNIEnv* env,
                                                                                              jobject /*self*/) {
    return entered(env, [] { return static_cast<jboolean>(kiro::media::isReady() ? JNI_TRUE : JNI_FALSE); });
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_open(JNIEnv* env, jobject /*self*/,
                                                                                        jobject source, jlong size,
                                                                                        jstring type, jboolean isFilm) {
    return entered(env, [&] {
        auto const bytes = kiro::made<ByteStream>(readingOf(env, source), size);
        auto const known = type == nullptr ? std::nullopt : std::optional(kiro::wideFrom(env, type));
        Kind const kind = isFilm == JNI_FALSE ? Kind::SOUND : Kind::FILM;
        return jlong{Shelf<Reader>::all().put(std::make_shared<Reader>(bytes.Get(), known, kind))};
    });
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_length(JNIEnv* env, jobject /*self*/,
                                                                                          jlong media) {
    return entered(env, [&] { return jlong{readerOf(media)->length()}; });
}

JNIEXPORT jintArray JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_shape(JNIEnv* env,
                                                                                             jobject /*self*/,
                                                                                             jlong media) {
    return entered(env, [&] {
        auto const shape = readerOf(media)->shape();
        return numbersFrom(env, std::array{
                                    numberOf(shape.width),
                                    numberOf(shape.height),
                                    numberOf(shape.across),
                                    numberOf(shape.down),
                                    numberOf(shape.frames),
                                    numberOf(shape.seconds),
                                    numberOf(shape.codec),
                                    numberOf(shape.degrees),
                                });
    });
}

JNIEXPORT jintArray JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_listen(JNIEnv* env,
                                                                                              jobject /*self*/,
                                                                                              jlong media) {
    return entered(env, [&] {
        auto const sound = readerOf(media)->listen();
        return numbersFrom(env, std::array{numberOf(sound.rate), numberOf(sound.channels)});
    });
}

JNIEXPORT jintArray JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_watch(JNIEnv* env,
                                                                                             jobject /*self*/,
                                                                                             jlong media, jint width,
                                                                                             jint height) {
    return entered(env, [&] {
        auto const pictures = readerOf(media)->watch(static_cast<UINT32>(width), static_cast<UINT32>(height));
        return numbersFrom(env, std::array{numberOf(pictures.width), numberOf(pictures.height), jint{pictures.stride}});
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_seek(JNIEnv* env, jobject /*self*/,
                                                                                       jlong media, jlong position) {
    entered(env, [&] { readerOf(media)->seek(position); });
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_take(JNIEnv* env, jobject /*self*/,
                                                                                        jlong media, jlongArray told) {
    return entered(env, [&] {
        auto const step = readerOf(media)->take();
        std::array const facts{
            jlong{(step.flags & OVER) != 0},
            jlong{(step.flags & BROKEN) != 0},
            jlong{step.time},
            jlong{step.sample ? step.sample->duration() : NONE},
            jlong{step.isChanged},
        };
        env->SetLongArrayRegion(told, 0, static_cast<jsize>(facts.size()), facts.data());
        return jlong{step.sample ? Shelf<Sample>::all().put(step.sample) : 0};
    });
}

JNIEXPORT jobject JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_content(JNIEnv* env,
                                                                                             jobject /*self*/,
                                                                                             jlong sample) {
    return entered(env, [&] {
        auto const content = Shelf<Sample>::all().get(sample)->content();
        return env->NewDirectByteBuffer(content.data(), static_cast<jlong>(content.size()));
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_release(JNIEnv* env, jobject /*self*/,
                                                                                          jlong sample) {
    entered(env, [&] { static_cast<void>(Shelf<Sample>::all().take(sample)); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_MediaLibrary_close(JNIEnv* env, jobject /*self*/,
                                                                                        jlong media) {
    entered(env, [&] { static_cast<void>(Shelf<Reader>::all().take(media)); });
}
