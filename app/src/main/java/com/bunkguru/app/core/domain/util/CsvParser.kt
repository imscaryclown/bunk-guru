package com.bunkguru.app.core.domain.util

/**
 * Shared RFC-4180 style CSV tokenizer used by subject and timetable CSV importers.
 */
object CsvParser {

    fun parseRows(content: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        for (rawLine in content.lines()) {
            val line = rawLine.trimEnd('\r')
            if (line.isBlank()) continue
            val cells = mutableListOf<String>()
            val current = StringBuilder()
            var inQuotes = false
            var idx = 0
            while (idx < line.length) {
                val ch = line[idx]
                when {
                    ch == '"' && inQuotes && idx + 1 < line.length && line[idx + 1] == '"' -> {
                        current.append('"')
                        idx++
                    }
                    ch == '"' -> inQuotes = !inQuotes
                    ch == ',' && !inQuotes -> {
                        cells += current.toString().trim()
                        current.clear()
                    }
                    else -> current.append(ch)
                }
                idx++
            }
            cells += current.toString().trim()
            rows += cells
        }
        return rows
    }
}
