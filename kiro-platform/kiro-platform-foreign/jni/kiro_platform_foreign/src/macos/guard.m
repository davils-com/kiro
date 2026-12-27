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

#include "call.h"
#include "kiro_platform_foreign_jni.h"

#include <CoreFoundation/CoreFoundation.h>
#import <Foundation/Foundation.h>
#include <stdio.h>
#include <string.h>

#define GUARD_NAME 128
#define GUARD_TEXT 512
#define GUARD_ATTEMPTS 1000

typedef struct Block {
    const void* type;
    int flags;
    int reserved;
    IMP function;
} Block;

extern void objc_autoreleasePoolPop(void* pool);

static const char* const guard_refused = "java/lang/IllegalArgumentException";
static const char* const guard_failed = "java/lang/IllegalStateException";

static void guard_throw(JNIEnv* env, const char* type, const char* problem, const char* place) {
    char text[GUARD_TEXT] = "";
    snprintf(text, sizeof(text), "%s in %s", problem, place);
    const jclass found = (*env)->FindClass(env, type);
    if (found != NULL) {
        (*env)->ThrowNew(env, found, text);
        (*env)->DeleteLocalRef(env, found);
    }
}

static void guard_name(id thrown, char* name) {
    @try {
        const bool is_exception = [thrown isKindOfClass:[NSException class]];
        NSString* const text = is_exception ? [(NSException*)thrown name] : NSStringFromClass([thrown class]);
        if ([text getCString:name maxLength:GUARD_NAME encoding:NSASCIIStringEncoding]) {
            return;
        }
    } @catch (...) {
        name[0] = '\0';
    }
    strlcpy(name, "An exception", GUARD_NAME);
}

static bool guard_run(JNIEnv* env, const char* place, void (^action)(void)) {
    char name[GUARD_NAME] = "";
    @try {
        action();
        return true;
    } @catch (id thrown) {
        guard_name(thrown, name);
    } @catch (...) {
        strlcpy(name, "A foreign exception", sizeof(name));
    }
    guard_throw(env, guard_failed, name, place);
    return false;
}

static bool guard_words(JNIEnv* env, const char* place, jlongArray values, jlong decimals, Words* words) {
    const jsize count = (*env)->GetArrayLength(env, values);
    if (count > SHAPE_MOST_WORDS) {
        guard_throw(env, guard_refused, "Too many arguments", place);
        return false;
    }
    words->count = (size_t)count;
    words->decimals = (uint64_t)decimals;
    (*env)->GetLongArrayRegion(env, values, 0, count, (jlong*)words->values);
    return !(*env)->ExceptionCheck(env);
}

static const char* guard_problem(Refusal refusal) {
    switch (refusal) {
    case REFUSAL_UNKNOWN:
        return "Unknown message";
    case REFUSAL_ARGUMENTS:
        return "Wrong arguments";
    default:
        return "Wrong answer";
    }
}

JNIEXPORT jlong JNICALL Java_com_davils_kiro_platform_foreign_macos_ObjectiveGuard_send(JNIEnv* env, jobject self,
                                                                                        jlong receiver, jlong parent,
                                                                                        jlong selector,
                                                                                        jlongArray words,
                                                                                        jlong decimals, jint answer) {
    (void)self;
    const SEL name = (SEL)selector;
    const char* const place = sel_getName(name);
    __block Words given = {0};
    if (receiver == 0 || !guard_words(env, place, words, decimals, &given)) {
        return 0;
    }
    const id object = (id)receiver;
    const Class type = parent == 0 ? object_getClass(object) : (Class)parent;
    const Message message = {.receiver = object, .type = type, .selector = name, .answer = (Answer)answer};
    __block Refusal refusal = REFUSAL_NONE;
    __block int64_t result = 0;
    const bool is_done = guard_run(env, place, ^{
      Call call = {0};
      refusal = call_message(&call, &message, &given);
      if (refusal == REFUSAL_NONE) {
          result = call_run(&call, class_getMethodImplementation(type, name));
      }
    });
    if (is_done && refusal != REFUSAL_NONE) {
        guard_throw(env, guard_refused, guard_problem(refusal), place);
    }
    return result;
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_macos_ObjectiveGuard_invoke(JNIEnv* env, jobject self,
                                                                                         jlong block, jlongArray words,
                                                                                         jlong decimals) {
    (void)self;
    __block Words given = {0};
    if (block == 0 || !guard_words(env, "a block", words, decimals, &given)) {
        return;
    }
    const Block* const target = (const Block*)block;
    __block Refusal refusal = REFUSAL_NONE;
    const bool is_done = guard_run(env, "a block", ^{
      Call call = {0};
      refusal = call_block(&call, target, &given);
      if (refusal == REFUSAL_NONE) {
          call_run(&call, target->function);
      }
    });
    if (is_done && refusal != REFUSAL_NONE) {
        guard_throw(env, guard_refused, guard_problem(refusal), "a block");
    }
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_macos_ObjectiveGuard_drain(JNIEnv* env, jobject self,
                                                                                        jlong pool) {
    (void)env;
    (void)self;
    bool is_left = pool != 0;
    for (int attempt = 0; is_left && attempt < GUARD_ATTEMPTS; attempt++) {
        @try {
            objc_autoreleasePoolPop((void*)pool);
            is_left = false;
        } @catch (...) {
            is_left = true;
        }
    }
}

JNIEXPORT void JNICALL Java_com_davils_kiro_platform_foreign_macos_ObjectiveGuard_turn(JNIEnv* env, jobject self) {
    (void)self;
    guard_run(env, "a run loop", ^{
      CFRunLoopRun();
    });
}
