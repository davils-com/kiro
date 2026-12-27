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

function(kiro_harden_macos target)
    foreach(language C OBJC)
        set_target_properties(${target} PROPERTIES
            ${language}_STANDARD 17
            ${language}_STANDARD_REQUIRED ON
            ${language}_EXTENSIONS OFF
            ${language}_VISIBILITY_PRESET hidden
        )
    endforeach()
    target_compile_options(${target} PRIVATE
        -Wall
        -Wextra
        -Wpedantic
        -Wconversion
        -Wsign-conversion
        -Wshadow
        -Wformat=2
        -Wstrict-prototypes
        -Wmissing-prototypes
        -Werror
        -fstack-protector-strong
        -fno-strict-aliasing
        -fno-common
        -ftrivial-auto-var-init=zero
        $<$<COMPILE_LANGUAGE:OBJC>:-fno-objc-arc>
    )
    target_compile_definitions(${target} PRIVATE $<$<CONFIG:Release>:_FORTIFY_SOURCE=2>)
    target_link_options(${target} PRIVATE -Wl,-dead_strip $<$<CONFIG:Release>:-Wl,-x>)
    kiro_harden_macos_architecture(${target})
    kiro_clang_tidy_macos(${target})
endfunction()

function(kiro_harden_macos_architecture target)
    if(CMAKE_SYSTEM_PROCESSOR STREQUAL "arm64")
        target_compile_options(${target} PRIVATE -mbranch-protection=standard)
        return()
    endif()
    target_compile_options(${target} PRIVATE -fcf-protection=full)
endfunction()

function(kiro_clang_tidy_macos target)
    find_program(KIRO_CLANG_TIDY clang-tidy)
    if(NOT KIRO_CLANG_TIDY)
        message(STATUS "clang-tidy is not installed, so ${target} is built without it")
        return()
    endif()
    set_target_properties(${target} PROPERTIES
        C_CLANG_TIDY "${KIRO_CLANG_TIDY}"
        OBJC_CLANG_TIDY "${KIRO_CLANG_TIDY}"
    )
endfunction()
