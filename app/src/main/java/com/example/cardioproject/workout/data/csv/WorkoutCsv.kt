package com.example.cardioproject.workout.data.csv

import com.example.cardioproject.core.common.domain.model.Tag
import com.example.cardioproject.workout.domain.model.WorkoutSession
import com.example.cardioproject.workout.domain.model.TabataPhaseStart

import com.example.cardioproject.workout.domain.model.WorkoutPhase
import kotlinx.serialization.json.Json
import java.io.PushbackReader
import java.io.Reader
import java.io.Writer

internal object WorkoutCsv {
    private val legacyHeader = listOf(
        "workout_id", "date_timestamp_ms", "duration_seconds", "title",
        "tag_id", "tag_name", "tag_color", "average_bpm", "max_bpm", "min_bpm", "heart_rate_samples"
    )

    private val header = legacyHeader + "tabata_phase_starts"

    fun write(writer: Writer, workouts: List<WorkoutSession>) {
        writer.write("\uFEFF")
        writer.writeRow(header)
        workouts.forEach { workout ->
            writer.writeRow(
                listOf(
                    workout.id.escapeText(),
                    workout.dateTimestamp.toString(),
                    workout.durationSec.toString(),
                    workout.title.escapeText(),
                    workout.tag?.id.orEmpty().escapeText(),
                    workout.tag?.name.orEmpty().escapeText(),
                    workout.tag?.color.orEmpty().escapeText(),
                    workout.averageHeartRate?.toString().orEmpty(),
                    workout.maxHeartRate?.toString().orEmpty(),
                    workout.minHeartRate?.toString().orEmpty(),
                    workout.heartRateHistory.joinToString(" "),
                    Json.encodeToString(workout.tabataPhaseStarts)
                )
            )
        }
    }

    fun read(source: Reader): List<WorkoutSession> {
        val reader = PushbackReader(source)
        val first = reader.read()
        if (first != -1 && first != '\uFEFF'.code) reader.unread(first)
        val columns = requireNotNull(reader.readRow()) { "Неверный заголовок CSV" }
        require(columns == header || columns == legacyHeader) { "Неверный заголовок CSV" }

        return buildList {
            while (true) {
                val row = reader.readRow() ?: break
                if (row == listOf("")) continue
                val workout = try {
                    require(row.size == columns.size)
                    row.toWorkout()
                } catch (_: IllegalArgumentException) {
                    throw IllegalArgumentException("Некорректные данные о тренировке №${size + 1}")
                }
                add(workout)
            }
        }
    }

    private fun List<String>.toWorkout(): WorkoutSession {
        val id = this[0].unescapeText()
        val duration = this[2].toInt()
        require(id.isNotBlank() && duration >= 0)

        val tagId = this[4].unescapeText()
        val tagName = this[5].unescapeText()
        val tagColor = this[6].unescapeText()
        val tag = if (tagId.isEmpty()) {
            require(tagName.isEmpty() && tagColor.isEmpty())
            null
        } else {
            require(tagId.isNotBlank() && tagName.isNotBlank() && tagColor.isNotBlank())
            Tag(tagId, tagName, tagColor)
        }

        val samples = this[10].takeIf { it.isNotEmpty() }
            ?.split(' ')?.map { it.toInt().also { bpm -> require(bpm >= 0) } }.orEmpty()
        val phases = getOrNull(11)?.let { Json.decodeFromString<List<TabataPhaseStart>>(it) }.orEmpty()
        phases.forEachIndexed { index, start ->
            require(start.phase != WorkoutPhase.FINISHED && start.sampleIndex in samples.indices)
            require(if (index == 0) start.sampleIndex == 0 else start.sampleIndex > phases[index - 1].sampleIndex)
        }

        return WorkoutSession(
            id = id,
            dateTimestamp = this[1].toLong(),
            durationSec = duration,
            title = this[3].unescapeText(),
            tag = tag,
            averageHeartRate = this[7].optionalBpm(),
            maxHeartRate = this[8].optionalBpm(),
            minHeartRate = this[9].optionalBpm(),
            heartRateHistory = samples,
            tabataPhaseStarts = phases
        )
    }

    private fun String.optionalBpm(): Int? =
        takeIf { it.isNotEmpty() }?.toInt()?.also { require(it >= 0) }

    private fun String.escapeText(): String {
        val first = trimStart().firstOrNull()
        return if (startsWith('\'') || first == '=' || first == '+' || first == '-' ||
            first == '@' || startsWith('\t') || startsWith('\r') || startsWith('\n')
        ) "'$this" else this
    }

    private fun String.unescapeText(): String = removePrefix("'")

    private fun Writer.writeRow(fields: List<String>) {
        write(fields.joinToString(",") { field -> "\"${field.replace("\"", "\"\"")}\"" })
        write("\r\n")
    }

    private fun PushbackReader.readRow(): List<String>? {
        var next = read()
        if (next == -1) return null

        val fields = mutableListOf<String>()
        while (true) {
            val field = StringBuilder()
            if (next == '"'.code) {
                while (true) {
                    next = read()
                    require(next != -1) { "Незакрытые кавычки в CSV" }
                    if (next == '"'.code) {
                        next = read()
                        if (next != '"'.code) break
                    }
                    field.append(next.toChar())
                }
            } else {
                while (next != -1 && next != ','.code && next != '\r'.code && next != '\n'.code) {
                    require(next != '"'.code) { "Некорректные кавычки в CSV" }
                    field.append(next.toChar())
                    next = read()
                }
            }
            fields.add(field.toString())

            when (next) {
                ','.code -> next = read()
                '\r'.code -> {
                    val afterCr = read()
                    if (afterCr != -1 && afterCr != '\n'.code) unread(afterCr)
                    return fields
                }
                '\n'.code, -1 -> return fields
                else -> throw IllegalArgumentException("Неверный разделитель в CSV")
            }
        }
    }
}
