# assay-plate-map

96-well assay plate-map tooling in Kotlin/JVM.

The tool parses CSV plate maps and validates the layout. Each row assigns a sample id and replicate number to a well, plus a role. It summarizes the plate and renders it as an ASCII grid. The example file models a cell-viability plate with triplicate unknowns and control wells in column A.

Kotlin 2.1.21, JVM target 21, Maven, JUnit 5.

## What is inside

`model/` holds `Well` (row A-H, column 1-12 with ordering), `Role`, `PlateEntry`, and `PlateMap` with its violation checks. `io/` is the CSV codec and grid renderer. `cli/` is the command-line front end. `examples/` holds the viability plate.

Validation catches duplicate wells and a sample id carrying two roles. It also flags a repeated replicate of the same sample, and the parser rejects malformed rows up front. `summarize` reports counts by role and wells per unknown sample.

## Quickstart

Requires JDK 21. Maven downloads the Kotlin plugin on first build.

```bash
mvn -q test
mvn -q -DskipTests compile exec:java -Dexec.args="validate examples/viability-plate.csv"
mvn -q exec:java -Dexec.args="summarize examples/viability-plate.csv"
mvn -q exec:java -Dexec.args="render examples/viability-plate.csv"
```

`validate` exits 1 when the map has violations and prints one line per finding. `render` prints the plate as an 8x12 grid.

| CSV role | grid char |
|---|---|
| unknown | U |
| negative_control | N |
| positive_control | P |
| blank | B |
| unoccupied |. |

## Tests

`mvn test` runs 12 tests without any services. Coverage includes well parsing and ordering, plus each validation rule. CSV header and row rejection are tested, along with the committed example plate, which must validate clean.
