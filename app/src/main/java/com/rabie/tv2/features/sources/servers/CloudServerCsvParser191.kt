package com.rabie.tv2.features.sources.servers

/** Pure CSV decoding for cloud-server rows; contains no Android or UI dependencies. */
internal object CloudServerCsvParser191 {
    internal data class Row(val name: String, val type: String, val host: String, val mac: String)

    fun parse(input: String): List<Row> {
        if (input.isBlank()) return emptyList()
        val records = parseRecords(input.removePrefix("\uFEFF"))
        if (records.size <= 1) return emptyList() // first record is the header
        return records.drop(1).mapNotNull { columns ->
            if (columns.size < 3) return@mapNotNull null
            val name = columns[0].trim()
            val type = columns[1].trim()
            val host = columns[2].trim()
            val mac = columns.getOrNull(3)?.trim().orEmpty()
            if (name.isBlank() || host.isBlank()) null else Row(name, type, host, mac)
        }
    }

    private fun parseRecords(input: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var fieldStarted = false
        var i = 0
        fun finishField() { row.add(field.toString()); field.setLength(0); fieldStarted = false }
        fun finishRecord() {
            finishField()
            if (row.any { it.isNotBlank() }) records.add(row.toList())
            row.clear()
        }
        while (i < input.length) {
            val c = input[i]
            when {
                c == '"' && quoted && i + 1 < input.length && input[i + 1] == '"' -> { field.append('"'); i++ }
                c == '"' && (!fieldStarted || quoted) -> { quoted = !quoted; fieldStarted = true }
                c == ',' && !quoted -> finishField()
                (c == '\n' || c == '\r') && !quoted -> {
                    finishRecord()
                    if (c == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
                }
                else -> { field.append(c); fieldStarted = true }
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) finishRecord()
        return records
    }
}
