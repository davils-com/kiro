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

#ifndef KIRO_MACOS_SHAPE_H
#define KIRO_MACOS_SHAPE_H

#include <ffi/ffi.h>
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#define SHAPE_MOST_WORDS 32
#define SHAPE_MOST_STRUCTURES 16
#define SHAPE_MOST_MEMBERS 64

typedef struct Words {
    int64_t values[SHAPE_MOST_WORDS];
    uint64_t decimals;
    size_t count;
    size_t taken;
} Words;

typedef struct Shapes {
    ffi_type structures[SHAPE_MOST_STRUCTURES];
    ffi_type* members[SHAPE_MOST_MEMBERS];
    size_t structure_count;
    size_t member_count;
} Shapes;

ffi_type* shape_of(Shapes* shapes, const char* encoding);
bool shape_is_decimal(const ffi_type* type);
bool shape_is_integer(const ffi_type* type);
bool shape_is_passable(const ffi_type* type);
bool shape_fill(const ffi_type* type, unsigned char* target, Words* words);
int64_t shape_word(const ffi_type* type, const void* answer);

#endif
