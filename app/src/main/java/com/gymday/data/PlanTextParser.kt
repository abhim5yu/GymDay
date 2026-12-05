package com.gymday.data

private val dayNames = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")

data class ParsedExercise(val name: String, val sets: Int, val reps: String)
data class ParsedDay(val dayOfWeek: Int, val exercises: List<ParsedExercise>)

/**
 * A plain local text parser for the "Import Workout Plan" screen. It recognises lines of the
 * form "Monday: Push-ups 3x10-12, Squats 3x15" or "Tuesday - Rest". This is a straightforward
 * rule-based parser (no network/AI call is made by this app).
 */
object PlanTextParser {
    private val setsRepsRegex = Regex("""(.+?)\s+(\d+)\s*[xX]\s*([\d-]+)""")

    fun parse(text: String): List<ParsedDay> {
        val result = mutableListOf<ParsedDay>()
        text.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach
            val sepIndex = line.indexOfFirst { it == ':' || it == '-' }
            if (sepIndex <= 0) return@forEach
            val dayToken = line.substring(0, sepIndex).trim().lowercase()
            val dayIndex = dayNames.indexOfFirst { dayToken.startsWith(it.take(3)) }
            if (dayIndex == -1) return@forEach
            val rest = line.substring(sepIndex + 1).trim()
            if (rest.isEmpty() || rest.contains("rest", ignoreCase = true)) {
                result += ParsedDay(dayIndex + 1, emptyList())
                return@forEach
            }
            val exercises = rest.split(",").mapNotNull { part ->
                val trimmed = part.trim()
                if (trimmed.isEmpty()) return@mapNotNull null
                val match = setsRepsRegex.find(trimmed)
                if (match != null) {
                    val (name, sets, reps) = match.destructured
                    ParsedExercise(name.trim(), sets.toIntOrNull() ?: 3, reps)
                } else {
                    ParsedExercise(trimmed, 3, "8-12")
                }
            }
            result += ParsedDay(dayIndex + 1, exercises)
        }
        return result
    }
}
