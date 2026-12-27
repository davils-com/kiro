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

#include "base/shelf.h"
#include "kiro_platform_foreign_jni.h"
#include "page.h"

#include <WebView2.h>
#include <jni.h>

using kiro::Shelf;
using kiro::web::Bytes;
using kiro::web::LARGEST_MESSAGE;
using kiro::web::Page;

namespace {

template <class Result, class Action> Result guarded(Result fallback, Action action) {
    try {
        return action();
    } catch (...) {
        return fallback;
    }
}

std::optional<Bytes> receivedBy(jlong id) {
    auto const page = Shelf<Page>::all().find(id);
    auto message = page ? page->receive() : std::nullopt;
    if (!message) {
        static_cast<void>(Shelf<Page>::all().take(id));
    }
    return message;
}

}

JNIEXPORT jstring JNICALL Java_com_davils_kiro_platform_foreign_windows_ChromiumLibrary_version(JNIEnv* env,
                                                                                                jobject /*self*/) {
    return guarded<jstring>(nullptr, [&]() -> jstring {
        LPWSTR written = nullptr;
        HRESULT const result = GetAvailableCoreWebView2BrowserVersionString(nullptr, &written);
        std::wstring const version = written != nullptr ? written : L"";
        CoTaskMemFree(written);
        return FAILED(result) || version.empty() ? nullptr : env->NewStringUTF(kiro::toNarrow(version).c_str());
    });
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_windows_ChromiumLibrary_open(JNIEnv* /*env*/,
                                                                                           jobject /*self*/) {
    return guarded<jlong>(0, [] {
        auto const page = std::make_shared<Page>();
        page->start();
        return jlong{Shelf<Page>::all().put(page)};
    });
}

JNIEXPORT jboolean JNICALL Java_com_davils_kiro_platform_foreign_windows_ChromiumLibrary_send(JNIEnv* env,
                                                                                              jobject /*self*/,
                                                                                              jlong page,
                                                                                              jbyteArray message) {
    return guarded<jboolean>(JNI_FALSE, [&]() -> jboolean {
        auto const found = Shelf<Page>::all().find(page);
        jsize const size = message == nullptr ? 0 : env->GetArrayLength(message);
        if (!found || size <= 0 || static_cast<std::size_t>(size) > LARGEST_MESSAGE + sizeof(std::uint32_t)) {
            return JNI_FALSE;
        }
        Bytes bytes(static_cast<std::size_t>(size));
        env->GetByteArrayRegion(message, 0, size, reinterpret_cast<jbyte*>(bytes.data()));
        return found->send(bytes) ? JNI_TRUE : JNI_FALSE;
    });
}

JNIEXPORT jbyteArray JNICALL Java_com_davils_kiro_platform_foreign_windows_ChromiumLibrary_receive(JNIEnv* env,
                                                                                                   jobject /*self*/,
                                                                                                   jlong page) {
    return guarded<jbyteArray>(nullptr, [&]() -> jbyteArray {
        auto const message = receivedBy(page);
        if (!message) {
            return nullptr;
        }
        auto const size = static_cast<jsize>(message->size());
        auto* const array = env->NewByteArray(size);
        if (array != nullptr) {
            env->SetByteArrayRegion(array, 0, size, reinterpret_cast<const jbyte*>(message->data()));
        }
        return array;
    });
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_windows_ChromiumLibrary_close(JNIEnv* /*env*/,
                                                                                           jobject /*self*/,
                                                                                           jlong page) {
    static_cast<void>(guarded<bool>(false, [&] {
        if (auto const found = Shelf<Page>::all().find(page)) {
            found->close();
        }
        return true;
    }));
}
