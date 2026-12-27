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
#include "toaster.h"

#include <array>

using kiro::entered;
using kiro::javaFrom;
using kiro::Listener;
using kiro::Shelf;
using kiro::wideFrom;
using kiro::toast::Reactions;
using kiro::toast::Toaster;

namespace {

Reactions reactionsOf(JNIEnv* env, jobject object) {
    auto const listener = std::make_shared<Listener>(env, object);
    auto* const activated = listener->method(env, "activated", "(Ljava/lang/String;Ljava/lang/String;)V");
    auto* const dismissed = listener->method(env, "dismissed", "(Ljava/lang/String;I)V");
    auto* const failed = listener->method(env, "failed", "(Ljava/lang/String;I)V");
    auto const tell = [listener](jmethodID method, const std::wstring& tag, std::int32_t number) {
        listener->tell([&](JNIEnv* own, jobject target) {
            std::array const values{jvalue{.l = javaFrom(own, tag)}, jvalue{.i = number}};
            own->CallVoidMethodA(target, method, values.data());
        });
    };
    return {
        .onActivated =
            [listener, activated](const std::wstring& tag, const std::wstring& arguments) {
                listener->tell([&](JNIEnv* own, jobject target) {
                    std::array const values{jvalue{.l = javaFrom(own, tag)}, jvalue{.l = javaFrom(own, arguments)}};
                    own->CallVoidMethodA(target, activated, values.data());
                });
            },
        .onDismissed = [tell, dismissed](const std::wstring& tag,
                                         std::int32_t reason) { tell(dismissed, tag, reason); },
        .onFailed = [tell, failed](const std::wstring& tag, std::int32_t code) { tell(failed, tag, code); },
    };
}

}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_ToastLibrary_open(JNIEnv* env, jobject /*self*/,
                                                                                        jstring application,
                                                                                        jobject listener) {
    return entered(env, [&] {
        auto const toaster = std::make_shared<Toaster>(wideFrom(env, application), reactionsOf(env, listener));
        return jlong{Shelf<Toaster>::all().put(toaster)};
    });
}

JNIEXPORT jint JNICALL Java_com_davils_kiro_platform_foreign_windows_ToastLibrary_setting(JNIEnv* env, jobject /*self*/,
                                                                                          jlong toaster) {
    return entered(env, [&] { return jint{Shelf<Toaster>::all().get(toaster)->setting()}; });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_ToastLibrary_show(JNIEnv* env, jobject /*self*/,
                                                                                       jlong toaster, jstring tag,
                                                                                       jstring content) {
    entered(env, [&] { Shelf<Toaster>::all().get(toaster)->show(wideFrom(env, tag), wideFrom(env, content)); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_ToastLibrary_remove(JNIEnv* env, jobject /*self*/,
                                                                                         jlong toaster, jstring tag) {
    entered(env, [&] { Shelf<Toaster>::all().get(toaster)->remove(wideFrom(env, tag)); });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_ToastLibrary_close(JNIEnv* env, jobject /*self*/,
                                                                                        jlong toaster) {
    entered(env, [&] { static_cast<void>(Shelf<Toaster>::all().take(toaster)); });
}
