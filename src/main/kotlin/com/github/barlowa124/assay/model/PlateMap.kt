package com.github.barlowa124.assay.model

/** A parsed plate layout plus its validation findings. */
data class PlateMap(val entries: List<PlateEntry>) {

    /** Structural problems found in the layout. An empty list means the map is usable. */
    data class Violation(val well: String?, val message: String)

    fun byWell(): Map<Well, PlateEntry> = entries.associateBy { it.well }

    fun validate(): List<Violation> {
        val violations = mutableListOf<Violation>()

        val duplicateWells = entries.groupingBy { it.well }.eachCount().filterValues { it > 1 }.keys
        duplicateWells.forEach { violations += Violation(it.toString(), "well listed more than once") }

        entries.groupBy { it.sampleId }.forEach { (sampleId, group) ->
            val roles = group.map { it.role }.toSet()
            if (roles.size > 1) {
                violations += Violation(
                    group.first().well.toString(),
                    "sample '$sampleId' appears with more than one role: " +
                            roles.joinToString(", ") { it.csvName },
                )
            }
            val replicateCounts = group.groupingBy { it.replicate }.eachCount()
            replicateCounts.filterValues { it > 1 }.keys.forEach { replicate ->
                violations += Violation(
                    null,
                    "sample '$sampleId' replicate $replicate listed more than once",
                )
            }
        }

        return violations.sortedWith(compareBy<Violation>({ it.well }, { it.message }))
    }

    fun isValid(): Boolean = validate().isEmpty()

    fun summarize(): Map<Role, Int> = entries.groupingBy { it.role }.eachCount()

    fun sampleCounts(): Map<String, Int> = entries
        .filter { it.role == Role.UNKNOWN }
        .groupingBy { it.sampleId }
        .eachCount()
}
