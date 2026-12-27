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

#pragma once

#include "com.h"

#include <exception>
#include <jni.h>
#include <string>
#include <string_view>

namespace kiro {

void refuse(JNIEnv* env, const char* reason);

[[nodiscard]] std::wstring wideFrom(JNIEnv* env, jstring text);

[[nodiscard]] jstring javaFrom(JNIEnv* env, std::wstring_view text);

template <class Action> auto entered(JNIEnv* env, Action action) -> decltype(action()) {
    try {
        return action();
    } catch (const std::exception& failure) {
        refuse(env, failure.what());
    } catch (...) {
        refuse(env, "Windows failed");
    }
    return decltype(action())();
}

class Attachment {
public:
    explicit Attachment(JavaVM* machine);
    Attachment(const Attachment&) = delete;
    Attachment(Attachment&&) = delete;
    Attachment& operator=(const Attachment&) = delete;
    Attachment& operator=(Attachment&&) = delete;
    ~Attachment();

    [[nodiscard]] JNIEnv* environment() const;

private:
    JavaVM* machine;
    JNIEnv* env = nullptr;
    bool isOwn = false;
};

class Listener {
public:
    Listener(JNIEnv* env, jobject object);
    Listener(const Listener&) = delete;
    Listener(Listener&&) = delete;
    Listener& operator=(const Listener&) = delete;
    Listener& operator=(Listener&&) = delete;
    ~Listener();

    [[nodiscard]] jmethodID method(JNIEnv* env, const char* name, const char* shape) const;

    template <class Answer, class Action> [[nodiscard]] Answer ask(Answer refusal, Action action) const {
        Attachment const attachment(machine);
        JNIEnv* const env = attachment.environment();
        if (env == nullptr) {
            return refusal;
        }
        Answer answer = refusal;
        if (env->PushLocalFrame(ROOM) == JNI_OK) {
            answer = action(env, object);
            answer = env->ExceptionCheck() == JNI_FALSE ? answer : refusal;
            env->PopLocalFrame(nullptr);
        }
        env->ExceptionClear();
        return answer;
    }

    template <class Action> void tell(Action action) const {
        static_cast<void>(ask(false, [&](JNIEnv* env, jobject target) {
            action(env, target);
            return true;
        }));
    }

private:
    static constexpr jint ROOM = 8;

    JavaVM* machine = nullptr;
    jobject object = nullptr;
};

}
