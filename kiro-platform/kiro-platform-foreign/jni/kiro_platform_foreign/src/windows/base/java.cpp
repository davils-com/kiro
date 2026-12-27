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

#include "java.h"

namespace kiro {

void refuse(JNIEnv* env, const char* reason) {
    if (env->ExceptionCheck() != JNI_FALSE) {
        return;
    }
    if (auto* const type = env->FindClass("java/lang/IllegalStateException"); type != nullptr) {
        env->ThrowNew(type, reason);
    }
}

std::wstring wideFrom(JNIEnv* env, jstring text) {
    jsize const length = env->GetStringLength(text);
    std::wstring wide(static_cast<std::size_t>(length), L'\0');
    env->GetStringRegion(text, 0, length, reinterpret_cast<jchar*>(wide.data()));
    return wide;
}

jstring javaFrom(JNIEnv* env, std::wstring_view text) {
    return env->NewString(reinterpret_cast<const jchar*>(text.data()), static_cast<jsize>(text.size()));
}

Attachment::Attachment(JavaVM* machine) : machine(machine) {
    void* found = nullptr;
    if (machine->GetEnv(&found, JNI_VERSION_10) == JNI_OK) {
        env = static_cast<JNIEnv*>(found);
        return;
    }
    isOwn = machine->AttachCurrentThreadAsDaemon(&found, nullptr) == JNI_OK;
    env = isOwn ? static_cast<JNIEnv*>(found) : nullptr;
}

Attachment::~Attachment() {
    if (isOwn) {
        machine->DetachCurrentThread();
    }
}

JNIEnv* Attachment::environment() const {
    return env;
}

Listener::Listener(JNIEnv* env, jobject object) : object(env->NewGlobalRef(object)) {
    env->GetJavaVM(&machine);
}

Listener::~Listener() {
    Attachment const attachment(machine);
    if (attachment.environment() != nullptr) {
        attachment.environment()->DeleteGlobalRef(object);
    }
}

jmethodID Listener::method(JNIEnv* env, const char* name, const char* shape) const {
    auto* const found = env->GetMethodID(env->GetObjectClass(object), name, shape);
    if (found == nullptr) {
        throw Broken(E_NOTIMPL);
    }
    return found;
}

}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* /*machine*/, void* /*reserved*/) {
    constexpr DWORD FOR_GOOD = GET_MODULE_HANDLE_EX_FLAG_PIN | GET_MODULE_HANDLE_EX_FLAG_FROM_ADDRESS;
    HMODULE own = nullptr;
    static_cast<void>(GetModuleHandleExW(FOR_GOOD, reinterpret_cast<LPCWSTR>(&JNI_OnLoad), &own));
    return JNI_VERSION_10;
}
