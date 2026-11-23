package com.github.barlowa124.assay.model

/** A well position on a 96-well plate: row A-H, column 1-12. */
data class Well(val row: Char, val col: Int) : Comparable<Well> {

    init {
        require(row in 'A'..'H') { "row must be A-H, got '$row'" }
        require(col in 1..12) { "column must be 1-12, got $col" }
    }

    override fun compareTo(other: Well): Int {
        val byRow = row.compareTo(other.row)
        return if (byRow != 0) byRow else col.compareTo(other.col)
    }

    override fun toString(): String = "$row%02d".format(col)

    companion object {
        private val FORMAT = Regex("""([A-H])([0-9]{1,2})""")

        fun parse(text: String): Well {
            val match = FORMAT.matchEntire(text.trim().uppercase())
                ?: throw IllegalArgumentException("not a plate well: '$text'")
            return Well(match.groupValues[1].single(), match.groupValues[2].toInt())
        }
    }
}
