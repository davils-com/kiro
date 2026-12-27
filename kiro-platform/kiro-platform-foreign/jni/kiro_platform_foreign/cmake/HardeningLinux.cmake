#
# Copyright 2026 Davils
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

include_guard(GLOBAL)

function(kiro_harden target)
    set_target_properties(${target} PROPERTIES
        C_STANDARD 17
        C_STANDARD_REQUIRED ON
        C_EXTENSIONS OFF
        POSITION_INDEPENDENT_CODE ON
    )
    target_compile_options(${target} PRIVATE
        -Wall
        -Wextra
        -Wpedantic
        -Wconversion
        -Wshadow
        -Wformat=2
        -Wstrict-prototypes
        -Wmissing-prototypes
        -Werror
        -Wno-error=deprecated-declarations
        -fPIE
        -fstack-protector-strong
        -fstack-clash-protection
        -fno-strict-aliasing
        -ftrivial-auto-var-init=zero
    )
    target_compile_definitions(${target} PRIVATE
        _GNU_SOURCE
        GLIB_VERSION_MIN_REQUIRED=GLIB_VERSION_2_70
        GLIB_VERSION_MAX_ALLOWED=GLIB_VERSION_2_70
        $<$<CONFIG:Release>:_FORTIFY_SOURCE=3>
    )
    target_link_options(${target} PRIVATE -pie -Wl,-z,relro -Wl,-z,now -Wl,-z,noexecstack -Wl,-z,separate-code)
    kiro_harden_branches(${target})
    kiro_strip(${target})
    kiro_clang_tidy(${target})
endfunction()

function(kiro_harden_branches target)
    if(CMAKE_SYSTEM_PROCESSOR MATCHES "^(aarch64|arm64)$")
        target_compile_options(${target} PRIVATE -mbranch-protection=standard)
        return()
    endif()
    target_compile_options(${target} PRIVATE -fcf-protection=full)
endfunction()

function(kiro_strip target)
    target_link_options(${target} PRIVATE $<$<CONFIG:Release>:-s>)
endfunction()

function(kiro_clang_tidy target)
    find_program(KIRO_CLANG_TIDY clang-tidy REQUIRED)
    set_target_properties(${target} PROPERTIES C_CLANG_TIDY "${KIRO_CLANG_TIDY}")
endfunction()
