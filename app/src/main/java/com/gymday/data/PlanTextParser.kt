package com.gymday.data

private val dayPrefixes = listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")

data class ParsedExercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val weight: String = "",
    val muscles: String = "",
    /** Steps joined with "|" (the format the exercise screen stores). */
    val steps: String = "",
    val notes: String = "",
    val mediaUrl: String? = null
)

data class ParsedDay(
    val dayOfWeek: Int,
    val exercises: List<ParsedExercise>,
    val splitName: String = if (exercises.isEmpty()) "Rest" else "Workout"
)

data class ParsedFood(
    val name: String,
    val daily: String,
    val weekly: String,
    val calories: Int,
    val proteinG: Double
)

data class ParsedPlan(val days: List<ParsedDay>, val foods: List<ParsedFood>)

private enum class Section { WORKOUTS, NUTRITION }

/**
 * Local, rule-based parser for the "Import Plan" screen (no network or AI call is made by the app).
 *
 * Main format (what the in-app AI prompt asks for):
 *   [WORKOUTS]
 *   Monday | Upper Body
 *   - Push-ups | 3x8-12 | weight: Bodyweight | muscles: Chest, Triceps | steps: a; b; c | notes: ... | image: https://...
 *   Tuesday | Rest
 *   [NUTRITION]
 *   - Eggs | daily: 4 pcs | weekly: 28 pcs | kcal: 288 | protein: 25.2
 *
 * The older one-line form still works: "Monday: Push-ups 3x10-12, Squats 3x15" or "Tuesday - Rest".
 */
object PlanTextParser {
    private val setsRepsRegex = Regex("""(\d+)\s*[xX×]\s*(\d+(?:\s*[-–]\s*\d+)?)""")
    private val dayRegex = Regex("""^(mon|tue|wed|thu|fri|sat|sun)[a-z]*\s*(?:[|:\-–—]\s*(.*))?$""", RegexOption.IGNORE_CASE)
    private val bulletRegex = Regex("""^(?:[-•*–]|\d+[.)])\s+(.*)$""")
    private val keyRegex = Regex(
        """^(weight|muscles?|steps?|notes?|image|gif|media|photo|url|link|daily|weekly|kcal|calories|protein)\s*[:=]\s*(.*)$""",
        RegexOption.IGNORE_CASE
    )
    private val intRegex = Regex("""\d+""")
    private val decimalRegex = Regex("""\d+(?:\.\d+)?""")

    fun parse(text: String): List<ParsedDay> = parsePlan(text).days

    fun parsePlan(text: String): ParsedPlan {
        val days = mutableListOf<ParsedDay>()
        val foods = mutableListOf<ParsedFood>()
        var section = Section.WORKOUTS
        var dayIdx = -1
        var split = ""
        var exs = mutableListOf<ParsedExercise>()

        fun flush() {
            if (dayIdx >= 0) {
                val name = if (exs.isEmpty()) split.ifBlank { "Rest" } else split.ifBlank { "Workout" }
                days += ParsedDay(dayIdx + 1, exs.toList(), name)
            }
            dayIdx = -1
            split = ""
            exs = mutableListOf()
        }

        for (raw in text.lines()) {
            var line = raw.trim().replace("**", "").replace("`", "").trim()
            line = line.trimStart('#').trim()
            if (line.isEmpty()) continue

            val header = line.trim('[', ']', ':', ' ').lowercase()
            if (header.startsWith("gymday plan")) continue
            if (header == "workouts" || header == "workout" || header == "workout plan") {
                flush(); section = Section.WORKOUTS; continue
            }
            if (header == "nutrition" || header == "nutrition plan" || header == "shopping list") {
                flush(); section = Section.NUTRITION; continue
            }

            if (section == Section.NUTRITION) {
                parseFood(bulletRegex.find(line)?.groupValues?.get(1) ?: line)?.let { foods += it }
                continue
            }

            val bullet = bulletRegex.find(line)
            if (bullet == null) {
                val m = dayRegex.find(line)
                if (m != null) {
                    flush()
                    dayIdx = dayPrefixes.indexOf(m.groupValues[1].lowercase())
                    val rest = m.groupValues[2].trim()
                    when {
                        rest.isEmpty() -> split = ""
                        setsRepsRegex.containsMatchIn(rest) -> rest.split(",").forEach { part ->
                            parseExercise(part)?.let { e -> exs.add(e) }
                        }
                        else -> split = rest
                    }
                }
                continue
            }
            if (dayIdx >= 0) parseExercise(bullet.groupValues[1])?.let { exs.add(it) }
        }
        flush()
        return ParsedPlan(days, foods)
    }

    private fun parseExercise(body: String): ParsedExercise? {
        val parts = body.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return null
        var name = parts[0]
        var sets = 3
        var reps = "8-12"
        var gotSets = false
        var weight = ""
        var muscles = ""
        var steps = ""
        var notes = ""
        var media: String? = null

        fun applySets(m: MatchResult) {
            sets = m.groupValues[1].toIntOrNull() ?: 3
            reps = m.groupValues[2].replace(" ", "").replace("–", "-")
            gotSets = true
        }

        setsRepsRegex.find(name)?.let { m ->
            applySets(m)
            name = name.removeRange(m.range).trim().trimEnd('-', ':', ' ').trim()
        }
        for (p in parts.drop(1)) {
            val k = keyRegex.find(p)
            if (k != null) {
                val key = k.groupValues[1].lowercase()
                val value = k.groupValues[2].trim()
                when (key) {
                    "weight" -> weight = value
                    "muscle", "muscles" -> muscles = value
                    "step", "steps" -> steps = value.split(';', '>').map { it.trim() }.filter { it.isNotEmpty() }.joinToString("|")
                    "note", "notes" -> notes = value
                    "image", "gif", "media", "photo", "url", "link" -> if (value.startsWith("http")) media = value
                }
            } else if (p.startsWith("http")) {
                media = p
            } else if (!gotSets) {
                setsRepsRegex.find(p)?.let { applySets(it) }
            }
        }
        if (name.isBlank()) return null
        return ParsedExercise(name, sets, reps, weight, muscles, steps, notes, media)
    }

    private fun parseFood(body: String): ParsedFood? {
        val parts = body.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 2) return null
        val fields = mutableMapOf<String, String>()
        for (p in parts.drop(1)) {
            keyRegex.find(p)?.let { fields[it.groupValues[1].lowercase()] = it.groupValues[2].trim() }
        }
        val kcal = (fields["kcal"] ?: fields["calories"])?.let { intRegex.find(it)?.value?.toIntOrNull() } ?: 0
        val protein = fields["protein"]?.let { decimalRegex.find(it)?.value?.toDoubleOrNull() } ?: 0.0
        return ParsedFood(parts[0], fields["daily"] ?: "", fields["weekly"] ?: "", kcal, protein)
    }
}
