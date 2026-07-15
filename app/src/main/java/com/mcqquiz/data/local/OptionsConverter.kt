package com.mcqquiz.data.local

import androidx.room.TypeConverter

/**
 * Room type converter for `List<String>` option lists.
 *
 * Uses a unit-separator control character as the delimiter — a character that
 * cannot appear in human-readable question text, so options are never split
 * incorrectly.
 */
class OptionsConverter {

    @TypeConverter
    fun fromList(options: List<String>): String =
        options.joinToString(separator = DELIMITER)

    @TypeConverter
    fun toList(raw: String): List<String> =
        if (raw.isEmpty()) emptyList() else raw.split(DELIMITER)

    private companion object {
        const val DELIMITER = "\u001F" // ASCII unit separator
    }
}
