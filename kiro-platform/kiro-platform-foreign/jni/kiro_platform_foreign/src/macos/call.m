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

#import <Foundation/Foundation.h>

#define CALL_HEAD 2

static void* call_room(Call* call, const ffi_type* type) {
    const size_t alignment = type->alignment;
    const size_t start = (call->used + alignment - 1) / alignment * alignment;
    if (start + type->size > CALL_ROOM) {
        return NULL;
    }
    call->used = start + type->size;
    return call->room + start;
}

static void call_put(Call* call, unsigned int index, const void* pointer) {
    void* const place = call_room(call, &ffi_type_pointer);
    memcpy(place, (const void*)&pointer, sizeof(pointer));
    call->values[index] = place;
}

static bool call_place(Call* call, unsigned int index, Words* words) {
    void* const place = call_room(call, call->types[index]);
    call->values[index] = place;
    return place != NULL && shape_fill(call->types[index], place, words);
}

static Refusal call_fill(Call* call, unsigned int start, unsigned int count, ffi_type* result, Words* words) {
    if (ffi_prep_cif(&call->shape, FFI_DEFAULT_ABI, count, result, call->types) != FFI_OK) {
        return REFUSAL_ARGUMENTS;
    }
    for (unsigned int index = start; index < count; index++) {
        if (!shape_is_passable(call->types[index]) || !call_place(call, index, words)) {
            return REFUSAL_ARGUMENTS;
        }
    }
    return words->taken == words->count ? REFUSAL_NONE : REFUSAL_ARGUMENTS;
}

static NSMethodSignature* call_signature(const Message* message) {
    const Method method = class_getInstanceMethod(message->type, message->selector);
    const char* const types = method == NULL ? NULL : method_getTypeEncoding(method);
    if (types != NULL) {
        return [NSMethodSignature signatureWithObjCTypes:types];
    }
    const bool is_own = object_getClass(message->receiver) == message->type;
    return is_own ? [message->receiver methodSignatureForSelector:message->selector] : nil;
}

static bool call_is_answered(const ffi_type* type, Answer answer) {
    switch (answer) {
    case ANSWER_INTEGER:
        return shape_is_integer(type);
    case ANSWER_DECIMAL:
        return shape_is_decimal(type);
    default:
        return type->type != FFI_TYPE_STRUCT;
    }
}

static NSUInteger call_arguments(SEL selector) {
    NSUInteger count = CALL_HEAD;
    for (const char* place = strchr(sel_getName(selector), ':'); place != NULL; place = strchr(place + 1, ':')) {
        count += 1;
    }
    return count;
}

static Refusal call_types(Call* call, NSMethodSignature* signature, const Message* message, ffi_type** result) {
    const NSUInteger count = signature.numberOfArguments;
    if (count != call_arguments(message->selector) || count > CALL_MOST_ARGUMENTS) {
        return REFUSAL_ARGUMENTS;
    }
    for (NSUInteger index = 0; index < count; index++) {
        ffi_type* const type = shape_of(&call->shapes, [signature getArgumentTypeAtIndex:index]);
        if (type == NULL || type->type == FFI_TYPE_VOID) {
            return REFUSAL_ARGUMENTS;
        }
        call->types[index] = type;
    }
    *result = shape_of(&call->shapes, signature.methodReturnType);
    return *result != NULL && call_is_answered(*result, message->answer) ? REFUSAL_NONE : REFUSAL_ANSWER;
}

Refusal call_message(Call* call, const Message* message, Words* words) {
    ffi_type* result = NULL;
    unsigned int count = 0;
    @autoreleasepool {
        NSMethodSignature* const signature = call_signature(message);
        const Refusal refusal = signature == nil ? REFUSAL_UNKNOWN : call_types(call, signature, message, &result);
        if (refusal != REFUSAL_NONE) {
            return refusal;
        }
        count = (unsigned int)signature.numberOfArguments;
    }
    call_put(call, 0, message->receiver);
    call_put(call, 1, message->selector);
    return call_fill(call, CALL_HEAD, count, result, words);
}

Refusal call_block(Call* call, const void* block, Words* words) {
    if (words->count > CALL_MOST_OF_A_BLOCK) {
        return REFUSAL_ARGUMENTS;
    }
    call->types[0] = &ffi_type_pointer;
    for (size_t index = 0; index < words->count; index++) {
        const bool is_decimal = ((words->decimals >> index) & 1U) != 0;
        call->types[index + 1] = is_decimal ? &ffi_type_double : &ffi_type_sint64;
    }
    call_put(call, 0, block);
    return call_fill(call, 1, (unsigned int)words->count + 1, &ffi_type_void, words);
}

int64_t call_run(Call* call, IMP function) {
    _Alignas(CALL_ALIGNMENT) unsigned char answer[CALL_ANSWER] = {0};
    ffi_call(&call->shape, FFI_FN(function), answer, call->values);
    return shape_word(call->shape.rtype, answer);
}
