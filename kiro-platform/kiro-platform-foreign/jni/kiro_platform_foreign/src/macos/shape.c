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

#include "shape.h"

#include <string.h>

#define SHAPE_QUALIFIERS "rnNoORVA"
#define SHAPE_DEEPEST 4
#define SHAPE_MOST_FLOATS 4

static ffi_type* shape_member(Shapes* shapes, const char** place, int depth);

static ffi_type* shape_number(char kind) {
    switch (kind) {
    case 'c':
        return &ffi_type_sint8;
    case 'B':
    case 'C':
        return &ffi_type_uint8;
    case 's':
        return &ffi_type_sint16;
    case 'S':
        return &ffi_type_uint16;
    case 'i':
    case 'l':
        return &ffi_type_sint32;
    case 'I':
    case 'L':
        return &ffi_type_uint32;
    case 'q':
        return &ffi_type_sint64;
    case 'Q':
        return &ffi_type_uint64;
    case 'f':
        return &ffi_type_float;
    case 'd':
        return &ffi_type_double;
    default:
        return NULL;
    }
}

static ffi_type* shape_kept(Shapes* shapes, ffi_type* const* found, size_t count) {
    const size_t left = SHAPE_MOST_MEMBERS - shapes->member_count;
    if (count == 0 || count >= left || shapes->structure_count == SHAPE_MOST_STRUCTURES) {
        return NULL;
    }
    ffi_type* const structure = &shapes->structures[shapes->structure_count];
    ffi_type** const members = &shapes->members[shapes->member_count];
    memcpy((void*)members, (const void*)found, count * sizeof(*found));
    members[count] = NULL;
    shapes->structure_count += 1;
    shapes->member_count += count + 1;
    *structure = (ffi_type){.type = FFI_TYPE_STRUCT, .elements = members};
    return structure;
}

static ffi_type* shape_structure(Shapes* shapes, const char** place, int depth) {
    ffi_type* found[SHAPE_MOST_WORDS] = {NULL};
    size_t count = 0;
    *place += strcspn(*place, "=}");
    if (depth > SHAPE_DEEPEST || **place != '=') {
        return NULL;
    }
    *place += 1;
    while (**place != '}') {
        ffi_type* const member = count < SHAPE_MOST_WORDS ? shape_member(shapes, place, depth) : NULL;
        if (member == NULL) {
            return NULL;
        }
        found[count] = member;
        count += 1;
    }
    *place += 1;
    return shape_kept(shapes, found, count);
}

static ffi_type* shape_member(Shapes* shapes, const char** place, int depth) {
    if (**place == '{') {
        return shape_structure(shapes, place, depth + 1);
    }
    ffi_type* const number = shape_number(**place);
    *place += number == NULL ? 0 : 1;
    return number;
}

ffi_type* shape_of(Shapes* shapes, const char* encoding) {
    const char* place = encoding + strspn(encoding, SHAPE_QUALIFIERS);
    switch (*place) {
    case 'v':
        return &ffi_type_void;
    case '@':
    case '#':
    case ':':
    case '*':
    case '^':
        return &ffi_type_pointer;
    default:
        return shape_member(shapes, &place, 0);
    }
}

bool shape_is_decimal(const ffi_type* type) {
    return type->type == FFI_TYPE_FLOAT || type->type == FFI_TYPE_DOUBLE;
}

bool shape_is_integer(const ffi_type* type) {
    return !shape_is_decimal(type) && type->type != FFI_TYPE_STRUCT && type->type != FFI_TYPE_VOID;
}

bool shape_is_passable(const ffi_type* type) {
    if (type->type != FFI_TYPE_STRUCT || type->alignment >= sizeof(void*)) {
        return true;
    }
    size_t count = 0;
    while (type->elements[count] != NULL && type->elements[count]->type == FFI_TYPE_FLOAT) {
        count += 1;
    }
    return type->elements[count] == NULL && count <= SHAPE_MOST_FLOATS;
}

static bool shape_put(const ffi_type* type, unsigned char* target, Words* words) {
    if (words->taken == words->count) {
        return false;
    }
    const int64_t word = words->values[words->taken];
    const bool is_decimal = ((words->decimals >> words->taken) & 1U) != 0;
    words->taken += 1;
    if (type->type == FFI_TYPE_FLOAT) {
        double wide = 0;
        memcpy(&wide, &word, sizeof(wide));
        const float narrow = (float)wide;
        memcpy(target, &narrow, sizeof(narrow));
    } else {
        memcpy(target, &word, type->size);
    }
    return is_decimal == shape_is_decimal(type);
}

bool shape_fill(const ffi_type* type, unsigned char* target, Words* words) {
    if (type->type != FFI_TYPE_STRUCT) {
        return shape_put(type, target, words);
    }
    size_t offset = 0;
    bool is_fitting = true;
    for (ffi_type** member = type->elements; is_fitting && *member != NULL; member++) {
        const size_t alignment = (*member)->alignment;
        offset = (offset + alignment - 1) / alignment * alignment;
        is_fitting = shape_fill(*member, target + offset, words);
        offset += (*member)->size;
    }
    return is_fitting;
}

static int64_t shape_wide(const void* answer) {
    float narrow = 0;
    memcpy(&narrow, answer, sizeof(narrow));
    const double wide = narrow;
    int64_t word = 0;
    memcpy(&word, &wide, sizeof(word));
    return word;
}

int64_t shape_word(const ffi_type* type, const void* answer) {
    int64_t word = 0;
    memcpy(&word, answer, sizeof(word));
    switch (type->type) {
    case FFI_TYPE_SINT8:
        return (int8_t)word;
    case FFI_TYPE_UINT8:
        return (uint8_t)word;
    case FFI_TYPE_SINT16:
        return (int16_t)word;
    case FFI_TYPE_UINT16:
        return (uint16_t)word;
    case FFI_TYPE_SINT32:
        return (int32_t)word;
    case FFI_TYPE_UINT32:
        return (uint32_t)word;
    case FFI_TYPE_FLOAT:
        return shape_wide(answer);
    default:
        return word;
    }
}
