/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui.changelog

import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

data class ChangelogEntry(
    val dateMillis: Long,
    val displayDate: String,
    val body: String,
)

/**
 * Faz o parse de um changelog em Markdown organizado por seções datadas.
 *
 * Formato esperado:
 * # 2-Dec-2026
 * - item um
 * - item dois
 *
 * # 20-Nov-2026
 * - outro item
 *
 * As entradas são retornadas ordenadas da mais recente para a mais antiga.
 */
object ChangelogParser {

    private val MONTHS = mapOf(
        "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "may" to 5, "jun" to 6,
        "jul" to 7, "july" to 7, "aug" to 8, "sep" to 9, "set" to 9, "oct" to 10,
        "nov" to 11, "dec" to 12,
    )

    private val MONTH_EN = mapOf(
        1 to "January", 2 to "February", 3 to "March", 4 to "April", 5 to "May",
        6 to "June", 7 to "July", 8 to "August", 9 to "September", 10 to "October",
        11 to "November", 12 to "December",
    )

    fun parse(markdown: String): List<ChangelogEntry> {
        val lines = markdown.lines()
        val entries = mutableListOf<ChangelogEntry>()
        var currentDate: LocalDate? = null
        val currentBody = StringBuilder()

        fun flush() {
            if (currentDate != null || currentBody.isNotEmpty()) {
                val body = currentBody.toString().trim()
                currentDate?.let { date ->
                    entries.add(
                        ChangelogEntry(
                            dateMillis = date.atStartOfDay(ZoneId.systemDefault())
                                .toInstant().toEpochMilli(),
                            displayDate = formatDateEn(date),
                            body = body,
                        ),
                    )
                }
            }
            currentBody.setLength(0)
        }

        val headerRegex = Regex("^#\\s+(\\d{1,2})-([A-Za-z]+)-(\\d{4})\\s*$")

        lines.forEach { line ->
            val headerMatch = headerRegex.matchEntire(line)
            if (headerMatch != null) {
                flush()
                val day = headerMatch.groupValues[1].toInt()
                val month = MONTHS[headerMatch.groupValues[2].lowercase()]
                    ?: throw IllegalArgumentException("Mês desconhecido: ${headerMatch.groupValues[2]}")
                val year = headerMatch.groupValues[3].toInt()
                currentDate = LocalDate.of(year, month, day)
            } else if (currentDate != null) {
                currentBody.append(line).append("\n")
            }
        }
        flush()

        return entries.sortedByDescending { it.dateMillis }
    }

    private fun formatDateEn(date: LocalDate): String =
        "${date.dayOfMonth} ${MONTH_EN[date.monthValue]!!}, ${date.year}"

    companion object {
        private const val HEADER_PREFIX = "# "
    }
}
