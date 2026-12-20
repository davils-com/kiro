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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * A message of the bus.
 *
 * @property type the kind, such as [CALL].
 * @property serial the number of the message.
 * @param fields the fields of the header by their code.
 * @param body the arguments.
 * @param order the byte order of the arguments.
 * @constructor Holds the message.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusMessage(
    public val type: Int,
    public val serial: Int,
    private val fields: Map<Int, Any>,
    private val body: ByteArray = ByteArray(0),
    private val order: ByteOrder = ByteOrder.LITTLE_ENDIAN,
) {
    /**
     * The path of the object.
     *
     * @since 1.0.0
     */
    public val path: String? get() = fields[PATH] as? String

    /**
     * The name of the method or the signal.
     *
     * @since 1.0.0
     */
    public val member: String? get() = fields[MEMBER] as? String

    /**
     * The interface of the method or the signal.
     *
     * @since 1.0.0
     */
    public val interfaceName: String? get() = fields[INTERFACE] as? String

    /**
     * The unique name of who sent the message, set by the bus.
     *
     * @since 1.0.0
     */
    public val sender: String? get() = fields[SENDER] as? String

    /**
     * The serial of the call this message answers.
     *
     * @since 1.0.0
     */
    public val replyTo: Int? get() = fields[REPLY_SERIAL] as? Int

    /**
     * The types of the arguments.
     *
     * @since 1.0.0
     */
    public val signature: String get() = fields[SIGNATURE] as? String ?: NONE

    /**
     * Reads the arguments from the first on.
     *
     * @return the reader.
     * @since 1.0.0
     */
    public fun reader(): DbusReader = DbusReader(bytes = body, order = order)

    /**
     * Writes the message as the bus takes it.
     *
     * @return the bytes.
     * @since 1.0.0
     */
    public fun encoded(): ByteArray {
        val writer = DbusWriter()
        listOf(LITTLE, type, 0, VERSION).forEach(writer::byte)
        writer.int(body.size)
        writer.int(serial)
        writer.array(HEADER_ALIGNMENT) { fields.forEach { [code, value] -> field(code, value) } }
        writer.align(HEADER_ALIGNMENT)
        writer.raw(body)
        return writer.toByteArray()
    }

    override fun toString(): String = "DbusMessage(type=$type)"

    private fun DbusWriter.field(code: Int, value: Any) {
        align(HEADER_ALIGNMENT)
        byte(code)
        when (value) {
            is Int -> variant("u") { int(value) }
            is String -> text(code = code, value = value)
        }
    }

    private fun DbusWriter.text(code: Int, value: String) {
        if (code == SIGNATURE) return variant("g") { signature(value) }
        variant("o".takeIf { code == PATH } ?: "s") { string(value) }
    }

    /**
     * The codes of the protocol and the reading of messages.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The kind of a call.
         *
         * @since 1.0.0
         */
        public const val CALL: Int = 1

        /**
         * The kind of an answer.
         *
         * @since 1.0.0
         */
        public const val REPLY: Int = 2

        /**
         * The kind of a refusal.
         *
         * @since 1.0.0
         */
        public const val ERROR: Int = 3

        /**
         * The kind of a signal.
         *
         * @since 1.0.0
         */
        public const val SIGNAL: Int = 4

        /**
         * The code of the path of the object.
         *
         * @since 1.0.0
         */
        public const val PATH: Int = 1

        /**
         * The code of the interface.
         *
         * @since 1.0.0
         */
        public const val INTERFACE: Int = 2

        /**
         * The code of the name of the method.
         *
         * @since 1.0.0
         */
        public const val MEMBER: Int = 3

        /**
         * The code of the serial an answer names.
         *
         * @since 1.0.0
         */
        public const val REPLY_SERIAL: Int = 5

        /**
         * The code of the name of the service.
         *
         * @since 1.0.0
         */
        public const val DESTINATION: Int = 6

        /**
         * The code of who sent the message.
         *
         * @since 1.0.0
         */
        public const val SENDER: Int = 7

        /**
         * The code of the types of the arguments.
         *
         * @since 1.0.0
         */
        public const val SIGNATURE: Int = 8

        /**
         * How many bytes tell the size of a message.
         *
         * @since 1.0.0
         */
        public const val PREFIX: Int = 16
        private const val NONE: String = ""
        private const val HEADER_ALIGNMENT: Int = 8
        private const val MAX_SIZE: Int = 1_048_576
        private const val LITTLE: Int = 'l'.code
        private const val BIG: Int = 'B'.code
        private const val VERSION: Int = 1
        private const val BODY_OFFSET: Int = 4
        private const val SERIAL_OFFSET: Int = 8
        private const val FIELDS_OFFSET: Int = 12

        /**
         * Reads how many bytes follow the first [PREFIX] bytes.
         *
         * @param prefix the first bytes.
         * @return the number of bytes.
         * @throws DbusException if the message is too large or its byte order is unknown.
         * @since 1.0.0
         */
        public fun remainderOf(prefix: ByteArray): Int {
            val buffer = ByteBuffer.wrap(prefix).order(orderOf(prefix))
            val body = buffer.getInt(BODY_OFFSET)
            val fields = buffer.getInt(FIELDS_OFFSET)
            val isSized = body in 0..MAX_SIZE && fields in 0..MAX_SIZE
            if (!isSized) throw DbusException("A message is too large")
            return aligned(fields) + body
        }

        /**
         * Reads a whole message.
         *
         * @param bytes the bytes.
         * @return the message.
         * @throws DbusException if it breaks the protocol.
         * @since 1.0.0
         */
        public fun decoded(bytes: ByteArray): DbusMessage {
            val order = orderOf(bytes)
            val buffer = ByteBuffer.wrap(bytes).order(order)
            val length = buffer.getInt(BODY_OFFSET)
            val header = ByteArray(bytes.size - length)
            bytes.copyInto(header, endIndex = header.size)
            val reader = DbusReader(bytes = header, order = order)
            repeat(FIELDS_OFFSET) { val _ = reader.byte() }
            return DbusMessage(
                type = bytes[1].toInt(),
                serial = buffer.getInt(SERIAL_OFFSET),
                fields = reader.fields(),
                body = bytes.copyOfRange(fromIndex = header.size, toIndex = bytes.size),
                order = order,
            )
        }

        private fun aligned(size: Int): Int = (size + HEADER_ALIGNMENT - 1) / HEADER_ALIGNMENT * HEADER_ALIGNMENT

        private fun orderOf(bytes: ByteArray): ByteOrder {
            val order = mapOf(LITTLE to ByteOrder.LITTLE_ENDIAN, BIG to ByteOrder.BIG_ENDIAN)
            return order[bytes.first().toInt()] ?: throw DbusException("A message has an unknown byte order")
        }
    }
}
