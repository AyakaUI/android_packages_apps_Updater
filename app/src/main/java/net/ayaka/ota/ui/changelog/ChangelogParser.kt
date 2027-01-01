/*
 * SPDX-FileCopyrightText: 2026 AyakaUI
 * SPDX-License-Identifier: Apache-2.0
 */

package net.ayaka.ota.ui.changelog

import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

data class ChangelogEntry(
    val dateMillis: Long,
    val displayDate: String,
    val body: String,
)

object ChangelogParser {
    private val datePatterns = listOf(
        Regex("\\d{4}-\\d{1,2}-\\d{1,2}"),
        Regex("\\d{1,2}[-/]\\d{1,2}[-/]\\d{4}"),
        Regex("\\d{1,2}-[A-Za-z]+-\\d{4}"),
        Regex("[A-Za-z]+\\s+\\d{1,2},?\\s+\\d{4}"),
        Regex("\\d{1,2}\\s+[A-Za-z]+\\s+\\d{4}"),
    )

    private val formatters = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("d-M-yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d/M/yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d-MMM-yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d-MMMM-yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("MMMM d yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH),
    )

    fun parse(markdown: String): List<ChangelogEntry> {
        val source = markdown.trim()
        if (source.isEmpty()) return emptyList()

        val entries = mutableListOf<ChangelogEntry>()
        var currentDate: LocalDate? = null
        val currentBody = StringBuilder()
        var foundDateHeading = false

        fun flush() {
            val date = currentDate ?: return
            val body = currentBody.toString().trim()
            if (body.isNotEmpty()) entries += date.toEntry(body)
            currentBody.setLength(0)
        }

        source.lines().forEach { line ->
            val heading = line.trim().takeIf { it.startsWith("#") }
            val date = heading?.let(::parseHeadingDate)
            if (date != null) {
                flush()
                currentDate = date
                foundDateHeading = true
            } else if (currentDate != null) {
                currentBody.append(line).append('\n')
            }
        }
        flush()

        // Some device changelogs are plain Markdown without dated headings. Keep their real
        // content visible rather than rendering an empty card just because the format differs.
        if (!foundDateHeading) {
            return listOf(ChangelogEntry(0L, "Latest changes", source))
        }

        return entries.sortedByDescending { it.dateMillis }
    }


    /**
     * Returns true only when a dated changelog entry matches the build timestamp.
     * OTA metadata timestamps are seconds since epoch; changelog headings are calendar dates.
     */
    fun hasEntryForBuildDate(markdown: String, buildTimestampSeconds: Long): Boolean {
        if (buildTimestampSeconds <= 0L) return false
        val buildDate = java.time.Instant.ofEpochSecond(buildTimestampSeconds)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        return parse(markdown).any { entry ->
            entry.dateMillis > 0L &&
                java.time.Instant.ofEpochMilli(entry.dateMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate() == buildDate
        }
    }

    private fun parseHeadingDate(heading: String): LocalDate? {
        val normalized = heading.trimStart('#').trim().removeSurroundingBrackets()
        val candidate = datePatterns.firstNotNullOfOrNull { pattern ->
            pattern.find(normalized)?.value
        } ?: return null

        for (formatter in formatters) {
            try {
                return LocalDate.parse(candidate, formatter)
            } catch (_: DateTimeParseException) {
                // Try the next supported date representation.
            }
        }
        return null
    }

    private fun String.removeSurroundingBrackets(): String =
        trim().removePrefix("[").removeSuffix("]").trim()

    private fun LocalDate.toEntry(body: String): ChangelogEntry = ChangelogEntry(
        dateMillis = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        displayDate = format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault())),
        body = body,
    )
}
