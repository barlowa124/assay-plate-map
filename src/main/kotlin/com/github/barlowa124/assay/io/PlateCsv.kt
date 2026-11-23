package com.github.barlowa124.assay.io

import com.github.barlowa124.assay.model.PlateEntry
import com.github.barlowa124.assay.model.PlateMap
import com.github.barlowa124.assay.model.Role
import com.github.barlowa124.assay.model.Well
import java.io.File

/** CSV plate maps: header row `well,sample_id,replicate,role`, one entry per line. */
object PlateCsv {

    private val HEADER = listOf("well", "sample_id", "replicate", "role")

    fun parse(text: String): PlateMap {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        require(lines.isNotEmpty()) { "empty plate map" }
        require(lines.first().split(',').map { it.trim() } == HEADER) {
            "header must be ${HEADER.joinToString(",")}, got '${lines.first()}'"
        }

        val entries = lines.drop(1).mapIndexed { index, line ->
            val cols = line.split(',').map { it.trim() }
            require(cols.size == 4) { "line ${index + 2}: expected 4 columns, got ${cols.size}: '$line'" }
            PlateEntry(
                well = Well.parse(cols[0]),
                sampleId = cols[1],
                replicate = cols[2].toIntOrNull()
                    ?: throw IllegalArgumentException("line ${index + 2}: replicate is not an integer: '${cols[2]}'"),
                role = Role.fromCsv(cols[3]),
            )
        }
        return PlateMap(entries)
    }

    fun parse(file: File): PlateMap = parse(file.readText())

    fun render(plate: PlateMap): String {
        val byWell = plate.byWell()
        val sb = StringBuilder()
        for (row in 'A'..'H') {
            sb.append(row).append(' ')
            for (col in 1..12) {
                val entry = byWell[Well(row, col)]
                sb.append(entry?.role?.renderChar ?: '.').append(' ')
            }
            sb.setLength(sb.length - 1) // drop the trailing separator space
            sb.appendLine()
        }
        return sb.toString().trimEnd()
    }
}
