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

package com.davils.kiro.translation.core.format

/**
 * A unit of measurement.
 *
 * @property id the name of the unit in CLDR and in a message, such as `kilometer-per-hour`.
 * @since 1.0.0
 */
public enum class MeasureUnit(public val id: String) {
    /**
     * Acres.
     *
     * @since 1.0.0
     */
    Acre("acre"),

    /**
     * Amperes.
     *
     * @since 1.0.0
     */
    Ampere("ampere"),

    /**
     * Bars.
     *
     * @since 1.0.0
     */
    Bar("bar"),

    /**
     * Bits.
     *
     * @since 1.0.0
     */
    Bit("bit"),

    /**
     * Bytes.
     *
     * @since 1.0.0
     */
    Byte("byte"),

    /**
     * Degrees Celsius.
     *
     * @since 1.0.0
     */
    Celsius("celsius"),

    /**
     * Centimetres.
     *
     * @since 1.0.0
     */
    Centimeter("centimeter"),

    /**
     * Cubic metres.
     *
     * @since 1.0.0
     */
    CubicMeter("cubic-meter"),

    /**
     * Days.
     *
     * @since 1.0.0
     */
    Day("day"),

    /**
     * Degrees of an angle.
     *
     * @since 1.0.0
     */
    Degree("degree"),

    /**
     * Degrees Fahrenheit.
     *
     * @since 1.0.0
     */
    Fahrenheit("fahrenheit"),

    /**
     * Fluid ounces.
     *
     * @since 1.0.0
     */
    FluidOunce("fluid-ounce"),

    /**
     * Feet.
     *
     * @since 1.0.0
     */
    Foot("foot"),

    /**
     * Gallons.
     *
     * @since 1.0.0
     */
    Gallon("gallon"),

    /**
     * Gigabits.
     *
     * @since 1.0.0
     */
    Gigabit("gigabit"),

    /**
     * Gigabytes.
     *
     * @since 1.0.0
     */
    Gigabyte("gigabyte"),

    /**
     * Gigawatts.
     *
     * @since 1.0.0
     */
    Gigawatt("gigawatt"),

    /**
     * Grams.
     *
     * @since 1.0.0
     */
    Gram("gram"),

    /**
     * Hectares.
     *
     * @since 1.0.0
     */
    Hectare("hectare"),

    /**
     * Hectopascals.
     *
     * @since 1.0.0
     */
    Hectopascal("hectopascal"),

    /**
     * Hertz.
     *
     * @since 1.0.0
     */
    Hertz("hertz"),

    /**
     * Hours.
     *
     * @since 1.0.0
     */
    Hour("hour"),

    /**
     * Inches.
     *
     * @since 1.0.0
     */
    Inch("inch"),

    /**
     * Kelvins.
     *
     * @since 1.0.0
     */
    Kelvin("kelvin"),

    /**
     * Kilobits.
     *
     * @since 1.0.0
     */
    Kilobit("kilobit"),

    /**
     * Kilobytes.
     *
     * @since 1.0.0
     */
    Kilobyte("kilobyte"),

    /**
     * Kilograms.
     *
     * @since 1.0.0
     */
    Kilogram("kilogram"),

    /**
     * Kilohertz.
     *
     * @since 1.0.0
     */
    Kilohertz("kilohertz"),

    /**
     * Kilometres.
     *
     * @since 1.0.0
     */
    Kilometer("kilometer"),

    /**
     * Kilometres per hour.
     *
     * @since 1.0.0
     */
    KilometerPerHour("kilometer-per-hour"),

    /**
     * Kilopascals.
     *
     * @since 1.0.0
     */
    Kilopascal("kilopascal"),

    /**
     * Kilowatts.
     *
     * @since 1.0.0
     */
    Kilowatt("kilowatt"),

    /**
     * Kilowatt hours.
     *
     * @since 1.0.0
     */
    KilowattHour("kilowatt-hour"),

    /**
     * Litres.
     *
     * @since 1.0.0
     */
    Liter("liter"),

    /**
     * Lux.
     *
     * @since 1.0.0
     */
    Lux("lux"),

    /**
     * Megabits.
     *
     * @since 1.0.0
     */
    Megabit("megabit"),

    /**
     * Megabytes.
     *
     * @since 1.0.0
     */
    Megabyte("megabyte"),

    /**
     * Megahertz.
     *
     * @since 1.0.0
     */
    Megahertz("megahertz"),

    /**
     * Megapascals.
     *
     * @since 1.0.0
     */
    Megapascal("megapascal"),

    /**
     * Megawatts.
     *
     * @since 1.0.0
     */
    Megawatt("megawatt"),

    /**
     * Metres.
     *
     * @since 1.0.0
     */
    Meter("meter"),

    /**
     * Metres per second.
     *
     * @since 1.0.0
     */
    MeterPerSecond("meter-per-second"),

    /**
     * Microseconds.
     *
     * @since 1.0.0
     */
    Microsecond("microsecond"),

    /**
     * Miles.
     *
     * @since 1.0.0
     */
    Mile("mile"),

    /**
     * Miles per hour.
     *
     * @since 1.0.0
     */
    MilePerHour("mile-per-hour"),

    /**
     * Scandinavian miles.
     *
     * @since 1.0.0
     */
    MileScandinavian("mile-scandinavian"),

    /**
     * Milliamperes.
     *
     * @since 1.0.0
     */
    Milliampere("milliampere"),

    /**
     * Millilitres.
     *
     * @since 1.0.0
     */
    Milliliter("milliliter"),

    /**
     * Millimetres.
     *
     * @since 1.0.0
     */
    Millimeter("millimeter"),

    /**
     * Milliseconds.
     *
     * @since 1.0.0
     */
    Millisecond("millisecond"),

    /**
     * Minutes.
     *
     * @since 1.0.0
     */
    Minute("minute"),

    /**
     * Months.
     *
     * @since 1.0.0
     */
    Month("month"),

    /**
     * Nanoseconds.
     *
     * @since 1.0.0
     */
    Nanosecond("nanosecond"),

    /**
     * Ohms.
     *
     * @since 1.0.0
     */
    Ohm("ohm"),

    /**
     * Ounces.
     *
     * @since 1.0.0
     */
    Ounce("ounce"),

    /**
     * Percent.
     *
     * @since 1.0.0
     */
    Percent("percent"),

    /**
     * Petabytes.
     *
     * @since 1.0.0
     */
    Petabyte("petabyte"),

    /**
     * Pounds.
     *
     * @since 1.0.0
     */
    Pound("pound"),

    /**
     * Seconds.
     *
     * @since 1.0.0
     */
    Second("second"),

    /**
     * Square kilometres.
     *
     * @since 1.0.0
     */
    SquareKilometer("square-kilometer"),

    /**
     * Square metres.
     *
     * @since 1.0.0
     */
    SquareMeter("square-meter"),

    /**
     * Stones.
     *
     * @since 1.0.0
     */
    Stone("stone"),

    /**
     * Terabits.
     *
     * @since 1.0.0
     */
    Terabit("terabit"),

    /**
     * Terabytes.
     *
     * @since 1.0.0
     */
    Terabyte("terabyte"),

    /**
     * Tons.
     *
     * @since 1.0.0
     */
    Ton("ton"),

    /**
     * Volts.
     *
     * @since 1.0.0
     */
    Volt("volt"),

    /**
     * Watts.
     *
     * @since 1.0.0
     */
    Watt("watt"),

    /**
     * Weeks.
     *
     * @since 1.0.0
     */
    Week("week"),

    /**
     * Yards.
     *
     * @since 1.0.0
     */
    Yard("yard"),

    /**
     * Years.
     *
     * @since 1.0.0
     */
    Year("year"),
}
