package com.github.barlowa124.assay

import com.github.barlowa124.assay.io.PlateCsv
import com.github.barlowa124.assay.model.PlateEntry
import com.github.barlowa124.assay.model.PlateMap
import com.github.barlowa124.assay.model.Role
import com.github.barlowa124.assay.model.Well
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class WellTest {

    @Test
    fun `parses and formats well positions`() {
        assertThat(Well.parse("a01")).isEqualTo(Well('A', 1))
        assertThat(Well.parse("H12")).isEqualTo(Well('H', 12))
        assertThat(Well('B', 7).toString()).isEqualTo("B07")
    }

    @Test
    fun `rejects malformed wells`() {
        assertThatThrownBy { Well.parse("I01") }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { Well.parse("A13") }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { Well.parse("A0") }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { Well.parse("well") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `orders wells by row then column`() {
        assertThat(listOf(Well('B', 1), Well('A', 12), Well('A', 1)).sorted())
            .containsExactly(Well('A', 1), Well('A', 12), Well('B', 1))
    }
}

class PlateMapTest {

    private fun entry(well: String, sample: String, rep: Int, role: Role) =
        PlateEntry(Well.parse(well), sample, rep, role)

    @Test
    fun `clean map has no violations`() {
        val plate = PlateMap(listOf(
            entry("A01", "S1", 1, Role.UNKNOWN),
            entry("A02", "S1", 2, Role.UNKNOWN),
            entry("A03", "NEG", 1, Role.NEGATIVE_CONTROL),
        ))
        assertThat(plate.validate()).isEmpty()
        assertThat(plate.isValid()).isTrue()
    }

    @Test
    fun `flags duplicate wells`() {
        val plate = PlateMap(listOf(
            entry("A01", "S1", 1, Role.UNKNOWN),
            entry("A01", "S2", 1, Role.UNKNOWN),
        ))
        assertThat(plate.validate().map { it.message })
            .anyMatch { it.contains("more than once") }
    }

    @Test
    fun `flags a sample carrying two roles`() {
        val plate = PlateMap(listOf(
            entry("A01", "S1", 1, Role.UNKNOWN),
            entry("A02", "S1", 1, Role.POSITIVE_CONTROL),
        ))
        assertThat(plate.validate().map { it.message })
            .anyMatch { it.contains("more than one role") }
    }

    @Test
    fun `flags repeated replicate of the same sample`() {
        val plate = PlateMap(listOf(
            entry("A01", "S1", 1, Role.UNKNOWN),
            entry("A02", "S1", 1, Role.UNKNOWN),
        ))
        assertThat(plate.validate().map { it.message })
            .anyMatch { it.contains("replicate 1") }
    }

    @Test
    fun `summarize counts roles and samples`() {
        val plate = PlateMap(listOf(
            entry("A01", "S1", 1, Role.UNKNOWN),
            entry("A02", "S1", 2, Role.UNKNOWN),
            entry("A03", "S2", 1, Role.UNKNOWN),
            entry("A04", "NEG", 1, Role.NEGATIVE_CONTROL),
        ))
        assertThat(plate.summarize()[Role.UNKNOWN]).isEqualTo(3)
        assertThat(plate.summarize()[Role.NEGATIVE_CONTROL]).isEqualTo(1)
        assertThat(plate.sampleCounts()).containsEntry("S1", 2).containsEntry("S2", 1)
    }
}

class PlateCsvTest {

    @Test
    fun `parses the example plate`() {
        val file = java.io.File("examples/viability-plate.csv")
        val plate = PlateCsv.parse(file)
        assertThat(plate.entries).hasSize(29)
        assertThat(plate.isValid()).isTrue()
        assertThat(plate.summarize()[Role.UNKNOWN]).isEqualTo(24)
    }

    @Test
    fun `rejects a bad header`() {
        assertThatThrownBy { PlateCsv.parse("well,sample\nA01,S1\n") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("header")
    }

    @Test
    fun `rejects malformed rows`() {
        assertThatThrownBy {
            PlateCsv.parse("well,sample_id,replicate,role\nA01,S1,x,unknown\n")
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("replicate")
    }

    @Test
    fun `renders an 8 by 12 grid`() {
        val plate = PlateMap(listOf(
            PlateEntry(Well('A', 1), "S1", 1, Role.UNKNOWN),
            PlateEntry(Well('H', 12), "NEG", 1, Role.NEGATIVE_CONTROL),
        ))
        val grid = PlateCsv.render(plate).lines()
        assertThat(grid).hasSize(8)
        assertThat(grid[0]).startsWith("A U")
        assertThat(grid[7]).endsWith("N")
        assertThat(grid[3]).contains(". . . . . . . . . . . .")
    }
}
