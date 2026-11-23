package com.github.barlowa124.assay.cli

import com.github.barlowa124.assay.io.PlateCsv
import com.github.barlowa124.assay.model.Role
import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """
usage: assay-plate-map <command> <plate.csv>

commands:
  validate   print validation violations, exit 1 when the map is unusable
  summarize  count entries by role and unknown samples by replicate count
  render     print the plate as an 8x12 ASCII grid
"""

fun main(args: Array<String>) {
    if (args.size != 2) {
        System.err.print(USAGE)
        exitProcess(2)
    }
    val (command, path) = args
    val plate = try {
        PlateCsv.parse(File(path))
    } catch (e: IllegalArgumentException) {
        System.err.println("parse error: ${e.message}")
        exitProcess(2)
    }

    when (command) {
        "validate" -> {
            val violations = plate.validate()
            if (violations.isEmpty()) {
                println("OK: ${plate.entries.size} wells, no violations")
            } else {
                violations.forEach { v ->
                    println("${v.well ?: "-"}: ${v.message}")
                }
                println("${violations.size} violation(s)")
                exitProcess(1)
            }
        }
        "summarize" -> {
            println("entries: ${plate.entries.size}")
            Role.entries.forEach { role ->
                println("  ${role.csvName}: ${plate.summarize()[role] ?: 0}")
            }
            val samples = plate.sampleCounts()
            println("unknown samples: ${samples.size}")
            samples.toSortedMap().forEach { (id, n) -> println("  $id: $n wells") }
        }
        "render" -> print(PlateCsv.render(plate))
        else -> {
            System.err.print(USAGE)
            exitProcess(2)
        }
    }
}
