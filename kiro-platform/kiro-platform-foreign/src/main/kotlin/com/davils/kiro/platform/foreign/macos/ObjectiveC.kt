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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val BLOCK_SIZE: Long = 40

private const val BLOCK_TAG_OFFSET: Long = 32

private const val BLOCK_FLAGS_OFFSET: Long = 8

private const val BLOCK_INVOKE_OFFSET: Long = 16

private const val BLOCK_DESCRIPTOR_OFFSET: Long = 24

private const val DESCRIPTOR_SIZE: Long = 16

private const val WORD: Long = 8

private const val GLOBAL_BLOCK: Int = 0x10000000

private const val BOOL_MASK: Int = 0xFF

private const val LONGEST_TEXT: Int = 65_536

/**
 * The runtime of Objective-C on macOS: classes, messages, strings, autorelease pools and blocks.
 *
 * Every message and every block goes through the native library of Kiro, see [NativeLibrary]. It compares the arguments
 * with what the method takes, so that a wrong number of arguments or a wrong kind of them is refused with an
 * [IllegalArgumentException], and it catches an exception that Objective-C raises, which arrives as an
 * [IllegalStateException] that names the exception and the message. An exception no call of Kiro stands above, such as
 * one a framework raises on a thread of its own or inside a block of Grand Central Dispatch, still ends the process, as
 * does a pointer to nothing. So whoever sends a message still asks first what an object is and what it answers.
 *
 * Integers are passed as `Int` or `Long`, a `BOOL` as `0` or `1`, floating point numbers as `Double`, objects and
 * other pointers as a [MemorySegment], and a structure as its numbers one after the other, such as the four of a
 * rectangle. A method with a variable number of arguments, such as `stringWithFormat:`, must not be called.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object ObjectiveC {
    private val system: SymbolLookup by lazy { Foreign.library("/usr/lib/libSystem.B.dylib") }

    /**
     * Finds a class by its name.
     *
     * @param name the name of the class.
     * @return the class, or a null pointer if there is none.
     * @since 1.0.0
     */
    public fun type(name: String): MemorySegment = ObjectiveRuntime.named(function = "objc_getClass", name = name)

    /**
     * Sends a message that answers with an object or a pointer.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @return the answer, or a null pointer if the receiver is one.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the receiver does not know the message or takes other arguments.
     * @since 1.0.0
     */
    public fun ask(receiver: MemorySegment, message: String, vararg arguments: Any): MemorySegment =
        MemorySegment.ofAddress(word(receiver = receiver, message = message, arguments = arguments.asList()))

    /**
     * Sends a message that returns a floating point number of 64 bits.
     *
     * @param receiver the instance or the class.
     * @param message the selector.
     * @return the number.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the receiver does not know the message or answers with another type.
     * @since 1.0.0
     */
    public fun decimal(receiver: MemorySegment, message: String): Double {
        val bits = ObjectiveCalls.send(receiver = receiver, message = message, answer = ObjectiveGuard.DECIMAL)
        return Double.fromBits(bits)
    }

    /**
     * Sends a message that answers with an integer.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @return the answer.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the receiver does not know the message or answers with another type.
     * @since 1.0.0
     */
    public fun number(receiver: MemorySegment, message: String): Long = word(receiver = receiver, message = message)

    /**
     * Sends a message that answers with a `BOOL`.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @return the answer.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the receiver does not know the message or takes other arguments.
     * @since 1.0.0
     */
    public fun flag(receiver: MemorySegment, message: String, vararg arguments: Any): Boolean =
        isSet(word(receiver = receiver, message = message, arguments = arguments.asList()).toInt())

    /**
     * Sends a message without an answer.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @param parent the class whose method runs, as `super` does; without one the method of the receiver runs.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the receiver does not know the message or takes other arguments.
     * @since 1.0.0
     */
    public fun tell(
        receiver: MemorySegment,
        message: String,
        vararg arguments: Any,
        parent: MemorySegment = MemorySegment.NULL,
    ) {
        val _ = ObjectiveCalls.send(
            receiver = receiver,
            message = message,
            arguments = arguments.asList(),
            answer = ObjectiveGuard.NOTHING,
            parent = parent,
        )
    }

    /**
     * Lets go of an object, `release`.
     *
     * @param instance the object.
     * @since 1.0.0
     */
    public fun release(instance: MemorySegment) {
        tell(instance, "release")
    }

    /**
     * Hands an object to the current autorelease pool, `autorelease`.
     *
     * @param instance the object.
     * @return the object.
     * @since 1.0.0
     */
    public fun autoreleased(instance: MemorySegment): MemorySegment = ask(instance, "autorelease")

    /**
     * Creates an autoreleased `NSString`.
     *
     * @param text the text.
     * @return the string.
     * @since 1.0.0
     */
    public fun string(text: String): MemorySegment = Arena.ofConfined().use { arena ->
        val characters = arena.allocateFrom(text, Charsets.UTF_16LE)
        ask(type("NSString"), "stringWithCharacters:length:", characters, text.length.toLong())
    }

    /**
     * Reads an `NSString`. A longer one is cut.
     *
     * An object that comes from outside of the process, such as the answer of a page, can be of any class, so it is
     * asked first whether it is a string.
     *
     * @param string the string, or a null pointer.
     * @param limit how many characters are read at most.
     * @return the text, or `null` for a null pointer and for an object that is no string.
     * @since 1.0.0
     */
    public fun text(string: MemorySegment, limit: Int = LONGEST_TEXT): String? {
        if (isNil(string) || !flag(string, "isKindOfClass:", type("NSString"))) return null
        val length = number(string, "length").coerceIn(minimumValue = 0, maximumValue = limit.toLong())
        return Arena.ofConfined().use { arena ->
            val characters = arena.allocate(ValueLayout.JAVA_CHAR, length)
            tell(string, "getCharacters:range:", characters, 0L, length)
            characters.toArray(ValueLayout.JAVA_CHAR).concatToString()
        }
    }

    /**
     * Creates an autoreleased `NSMutableArray`.
     *
     * @param objects the elements.
     * @return the array.
     * @since 1.0.0
     */
    public fun array(objects: List<MemorySegment>): MemorySegment {
        val array = ask(type("NSMutableArray"), "array")
        objects.forEach { item -> tell(array, "addObject:", item) }
        return array
    }

    /**
     * Runs a call inside an autorelease pool, which is drained afterwards even if the call throws. An object that
     * raises an exception while it is released changes nothing for the others and for the result.
     *
     * @param T the type of the result.
     * @param call the call.
     * @return what the call returned.
     * @since 1.0.0
     */
    public fun <T> pooled(call: () -> T): T = ObjectiveCalls.pooled(call)

    /**
     * Creates a global block without captures that lives as long as the process.
     *
     * @param invoke the function the block calls, whose first argument is the block.
     * @return the block.
     * @since 1.0.0
     */
    public fun block(invoke: MemorySegment): MemorySegment = block(invoke = invoke, tag = 0, arena = Arena.global())

    /**
     * Creates a block that carries a number, by which its function finds what it belongs to.
     *
     * @param invoke the function the block calls, whose first argument is the block.
     * @param tag the number, see [tagOf].
     * @param arena holds the block, for at least as long as somebody can call it.
     * @return the block.
     * @since 1.0.0
     */
    public fun block(invoke: MemorySegment, tag: Long, arena: Arena): MemorySegment {
        val descriptor = arena.allocate(DESCRIPTOR_SIZE, WORD)
        descriptor.set(ValueLayout.JAVA_LONG, WORD, BLOCK_SIZE)
        val block = arena.allocate(BLOCK_SIZE, WORD)
        block.set(ValueLayout.JAVA_LONG, BLOCK_TAG_OFFSET, tag)
        block.set(ValueLayout.ADDRESS, 0, system.find("_NSConcreteGlobalBlock").orElseThrow())
        block.set(ValueLayout.JAVA_INT, BLOCK_FLAGS_OFFSET, GLOBAL_BLOCK)
        block.set(ValueLayout.ADDRESS, BLOCK_INVOKE_OFFSET, invoke)
        block.set(ValueLayout.ADDRESS, BLOCK_DESCRIPTOR_OFFSET, descriptor)
        return block
    }

    /**
     * Reads the number a block of Kiro carries.
     *
     * @param block the block.
     * @return its number.
     * @since 1.0.0
     */
    public fun tagOf(block: MemorySegment): Long =
        block.reinterpret(BLOCK_SIZE).get(ValueLayout.JAVA_LONG, BLOCK_TAG_OFFSET)

    /**
     * Calls a block without a result.
     *
     * @param block the block.
     * @param arguments its arguments after the block itself, at most five.
     * @throws IllegalStateException if the block raised an exception.
     * @throws IllegalArgumentException if there are too many arguments.
     * @since 1.0.0
     */
    public fun run(block: MemorySegment, vararg arguments: Any) {
        ObjectiveCalls.run(block = block, arguments = arguments.asList())
    }

    /**
     * Runs the run loop of this thread until somebody stops it, `CFRunLoopRun`.
     *
     * @throws IllegalStateException if something the loop ran raised an exception, after which it can run again.
     * @since 1.0.0
     */
    public fun runLoop(): Unit = ObjectiveCalls.turn()

    /**
     * Creates and registers a subclass of `NSObject`.
     *
     * @param name the name of the class, unique in the process.
     * @param types the type encoding of every method.
     * @param methods the implementations by their selector.
     * @return the class.
     * @since 1.0.0
     */
    public fun subclass(name: String, types: String, methods: Map<String, MemorySegment>): MemorySegment =
        Arena.ofConfined().use { arena ->
            val parent = listOf(type("NSObject"), arena.allocateFrom(name), 0L)
            val created = Foreign.pointer(ObjectiveRuntime.symbol("objc_allocateClassPair"), parent)
            methods.forEach { [message, method] ->
                val _ = amend(created, ObjectiveMethod(message = message, types = types, function = method))
            }
            Foreign.run(ObjectiveRuntime.symbol("objc_registerClassPair"), listOf(created))
            created
        }

    /**
     * Creates and registers a subclass of any class.
     *
     * @param name the name of the class, unique in the process.
     * @param parent the class it extends.
     * @param methods its methods.
     * @return the class.
     * @since 1.0.0
     */
    public fun extend(name: String, parent: MemorySegment, methods: List<ObjectiveMethod>): MemorySegment =
        Arena.ofConfined().use { arena ->
            val created = Foreign.pointer(
                function = ObjectiveRuntime.symbol("objc_allocateClassPair"),
                arguments = listOf(parent, arena.allocateFrom(name), 0L),
            )
            methods.forEach { method -> val _ = amend(type = created, method = method) }
            Foreign.run(ObjectiveRuntime.symbol("objc_registerClassPair"), listOf(created))
            created
        }

    /**
     * Adds a method to a class that has none of that name itself, whether it inherits one or not.
     *
     * @param type the class.
     * @param method the method.
     * @return whether it was added. It is not when the class has the method already, which then stays.
     * @since 1.0.0
     */
    public fun amend(type: MemorySegment, method: ObjectiveMethod): Boolean = Arena.ofConfined().use { arena ->
        val arguments = listOf(type, selector(method.message), method.function, arena.allocateFrom(method.types))
        isSet(Foreign.integer(ObjectiveRuntime.symbol("class_addMethod"), arguments))
    }

    /**
     * Sends a message to what a class inherited, as `super` does, and answers with an object.
     *
     * @param receiver the object.
     * @param parent the class whose method runs.
     * @param message the selector.
     * @param arguments the arguments.
     * @return the answer.
     * @throws IllegalStateException if the message raised an exception.
     * @throws IllegalArgumentException if the class does not know the message or takes other arguments.
     * @since 1.0.0
     */
    public fun inherited(
        receiver: MemorySegment,
        parent: MemorySegment,
        message: String,
        vararg arguments: Any,
    ): MemorySegment {
        val answer = ObjectiveCalls.send(
            receiver = receiver,
            message = message,
            arguments = arguments.asList(),
            answer = ObjectiveGuard.WORD,
            parent = parent,
        )
        return MemorySegment.ofAddress(answer)
    }

    /**
     * Finds or registers a selector.
     *
     * @param name the name of the selector.
     * @return the selector.
     * @since 1.0.0
     */
    public fun selector(name: String): MemorySegment =
        ObjectiveRuntime.named(function = "sel_registerName", name = name)

    /**
     * Tells whether a pointer is `nil`.
     *
     * @param instance the pointer.
     * @return whether it points nowhere.
     * @since 1.0.0
     */
    public fun isNil(instance: MemorySegment): Boolean = instance.address() == 0L

    private fun isSet(answer: Int): Boolean = answer and BOOL_MASK != 0

    private fun word(receiver: MemorySegment, message: String, arguments: List<Any> = emptyList()): Long =
        ObjectiveCalls.send(
            receiver = receiver,
            message = message,
            arguments = arguments,
            answer = ObjectiveGuard.WORD,
        )
}
