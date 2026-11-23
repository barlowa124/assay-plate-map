package com.github.barlowa124.assay.model

/** One occupied well: sample id, replicate number, and role. */
data class PlateEntry(
    val well: Well,
    val sampleId: String,
    val replicate: Int,
    val role: Role,
)
