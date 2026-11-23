package com.github.barlowa124.assay.model

/** Well role in an assay layout. */
enum class Role(val csvName: String, val renderChar: Char) {
    UNKNOWN("unknown", 'U'),
    NEGATIVE_CONTROL("negative_control", 'N'),
    POSITIVE_CONTROL("positive_control", 'P'),
    BLANK("blank", 'B');

    companion object {
        fun fromCsv(text: String): Role = entries.firstOrNull { it.csvName == text.trim() }
            ?: throw IllegalArgumentException("unknown role: '$text'")
    }
}
