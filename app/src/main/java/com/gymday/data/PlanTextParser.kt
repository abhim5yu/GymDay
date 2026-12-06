package com.gymday.data

import org.json.JSONArray
import org.json.JSONObject

private val dayPrefixes = listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")

data class ParsedExercise(
    val name: String, val sets: Int, val reps: String, val weight: String = "",
    val muscles: String = "", val steps: String = "", val notes: String = "", val mediaUrl: String? = null
)
data class ParsedDay(val dayOfWeek: Int, val exercises: List<ParsedExercise>, val splitName: String = if (exercises.isEmpty()) "Rest" else "Workout")
data class ParsedFood(val name: String, val daily: String, val weekly: String, val calories: Int, val proteinG: Double, val category: String = "Other")
data class ParsedPlan(val days: List<ParsedDay>, val foods: List<ParsedFood>)

private enum class Section { WORKOUTS, NUTRITION }

/** JSON is preferred; the previous text format remains supported for older plans. */
object PlanTextParser {
    private val setsRepsRegex = Regex("""(\d+)\s*[xX×]\s*(\d+(?:\s*[-–]\s*\d+)?)""")
    private val dayRegex = Regex("""^(mon|tue|wed|thu|fri|sat|sun)[a-z]*\s*(?:[|:\-–—]\s*(.*))?$""", RegexOption.IGNORE_CASE)
    private val bulletRegex = Regex("""^(?:[-•*–]|\d+[.)])\s+(.*)$""")
    private val keyRegex = Regex("""^(weight|muscles?|steps?|notes?|image|gif|media|photo|url|link|daily|weekly|kcal|calories|protein|category)\s*[:=]\s*(.*)$""", RegexOption.IGNORE_CASE)
    private val intRegex = Regex("""\d+""")
    private val decimalRegex = Regex("""\d+(?:\.\d+)?""")

    fun parse(text: String): List<ParsedDay> = parsePlan(text).days

    fun parsePlan(text: String): ParsedPlan {
        val json = extractJson(text)
        if (json != null) {
            return try { parseJson(JSONObject(desanitizeMarkdownEscapes(json))) }
            catch (e: Exception) { throw IllegalArgumentException("Invalid GymDay JSON: ${e.message ?: "check the JSON structure"}") }
        }
        return parseLegacyText(text)
    }

    private fun extractJson(text: String): String? {
        val cleaned = text.trim().removePrefix("```json").removePrefix("```JSON")
            .removePrefix("```").removeSuffix("```").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        return if (start >= 0 && end > start) cleaned.substring(start, end + 1) else null
    }

    /**
     * Some AI chat UIs let you copy their *markdown source* rather than the rendered reply —
     * square brackets (and a few other markdown-special characters) come through backslash-escaped,
     * e.g. `\["Mon", "Thu"\]` instead of `["Mon", "Thu"]`. That isn't valid JSON and fails to parse
     * with a cryptic "Expected literal value" error pointing at the first array. Undo that escaping
     * before parsing — this mirrors the same fix already present in the reference HTML prototype's
     * own `parseAI()` (`.replace(/\\([\[\]_*#~-])/g,'$1')`), which this Kotlin port had not picked up.
     */
    private fun desanitizeMarkdownEscapes(json: String): String =
        json.replace(Regex("""\\([\[\]_*#~-])"""), "$1")

    private fun parseJson(root: JSONObject): ParsedPlan {
        val days = mutableListOf<ParsedDay>()
        val workouts = root.optJSONArray("workouts") ?: JSONArray()
        for (i in 0 until workouts.length()) {
            val entry = workouts.optJSONObject(i) ?: continue

            // Alternate schema: one workout (identified by "name") repeated across several
            // "days", with a flat "exercises" list (sets/reps/weight only — no activity "type",
            // no nested weight object). This is the shape produced by the reference HTML
            // prototype's own AI-import prompt, which differs from this app's PlanPrompt format
            // (one entry per single "day" + an "activities" list). Detect it by the presence of
            // a "days" array (the original schema only ever has a single "day" string) and handle
            // it by fanning the same exercise list out across each listed day.
            val altDays = entry.optJSONArray("days")
            if (altDays != null && entry.has("exercises")) {
                val splitName = entry.optString("name").trim().ifBlank { "Workout" }
                val exercisesJson = entry.optJSONArray("exercises") ?: JSONArray()
                val exercises = mutableListOf<ParsedExercise>()
                for (j in 0 until exercisesJson.length()) {
                    val ex = exercisesJson.optJSONObject(j) ?: continue
                    val name = ex.optString("name").trim()
                    if (name.isBlank()) continue
                    val sets = ex.optInt("sets", 1).coerceAtLeast(1)
                    val repsValue = ex.opt("reps")
                    val reps = if (repsValue == null || repsValue == JSONObject.NULL) "—" else repsValue.toString()
                    val weightRaw = ex.opt("weight")
                    val weight = when {
                        weightRaw == null || weightRaw == JSONObject.NULL -> ""
                        weightRaw.toString() in setOf("0", "0.0") -> ""
                        else -> "${weightRaw} kg"
                    }
                    exercises += ParsedExercise(name = name, sets = sets, reps = reps, weight = weight)
                }
                for (k in 0 until altDays.length()) {
                    val dName = altDays.optString(k).trim().lowercase()
                    val dIndex = dayPrefixes.indexOfFirst { dName.startsWith(it) }
                    if (dIndex >= 0) days += ParsedDay(dIndex + 1, exercises, splitName)
                }
                continue
            }

            val dayName = entry.optString("day").trim().lowercase()
            val dayIndex = dayPrefixes.indexOfFirst { dayName.startsWith(it) }
            if (dayIndex < 0) continue
            val exercises = mutableListOf<ParsedExercise>()
            val activities = entry.optJSONArray("activities") ?: JSONArray()
            for (j in 0 until activities.length()) {
                val activity = activities.optJSONObject(j) ?: continue
                val name = activity.optString("name").trim()
                if (name.isBlank()) continue
                val sets = activity.optInt("sets", 1).coerceAtLeast(1)
                val repsValue = activity.opt("reps")
                val reps = if (repsValue == null || repsValue == JSONObject.NULL) "—" else repsValue.toString()
                val weightValue = activity.opt("weight")
                val weight = when (weightValue) {
                    is JSONObject -> {
                        val value = weightValue.opt("value")
                        if (value == null || value == JSONObject.NULL) "" else
                            listOf(value.toString(), weightValue.optString("unit"), weightValue.optString("type"))
                                .filter { it.isNotBlank() }.joinToString(" ")
                    }
                    null, JSONObject.NULL -> ""
                    else -> weightValue.toString()
                }
                val details = mutableListOf<String>()
                activity.optString("type").takeIf { it.isNotBlank() }?.let { details += "Type: $it" }
                activity.opt("duration_minutes")?.takeUnless { it == JSONObject.NULL }?.let { details += "Duration: $it min" }
                activity.opt("distance_km")?.takeUnless { it == JSONObject.NULL }?.let { details += "Distance: $it km" }
                activity.opt("rounds")?.takeUnless { it == JSONObject.NULL }?.let { details += "Rounds: $it" }
                activity.opt("rest_seconds")?.takeUnless { it == JSONObject.NULL }?.let { details += "Rest: $it sec" }
                val equipment = activity.optJSONArray("equipment").toStringList()
                if (equipment.isNotEmpty()) details += "Equipment: ${equipment.joinToString()}"
                activity.optString("notes").takeIf { it.isNotBlank() }?.let { details += it }
                val stepsArray = activity.optJSONArray("steps").toStringList()
                val steps = if (stepsArray.isNotEmpty()) stepsArray.joinToString("|") else activity.optString("steps")
                exercises += ParsedExercise(
                    name = name, sets = sets, reps = reps, weight = weight,
                    muscles = activity.optString("muscles"), steps = steps,
                    notes = details.joinToString("\n"),
                    mediaUrl = activity.optString("media_url").takeIf { it.startsWith("http") }
                )
            }
            days += ParsedDay(dayIndex + 1, exercises, entry.optString("focus").ifBlank { if (exercises.isEmpty()) "Rest" else "Workout" })
        }

        val foods = mutableListOf<ParsedFood>()
        val nutrition = root.optJSONObject("nutrition")
        val shopping = nutrition?.optJSONArray("shopping_list") ?: JSONArray()
        for (i in 0 until shopping.length()) {
            val item = shopping.optJSONObject(i) ?: continue
            val name = item.optString("name").trim()
            if (name.isNotBlank()) {
                val unit = item.optString("unit")
                foods += ParsedFood(name, quantity(item, "daily_quantity", unit), quantity(item, "weekly_quantity", unit),
                    item.optInt("daily_calories", 0), item.optDouble("daily_protein_g", 0.0), item.optString("category").ifBlank { "Other" })
            }
        }
        // Use meal foods as a fallback grocery list when shopping_list is absent.
        if (foods.isEmpty()) {
            val meals = nutrition?.optJSONArray("meals") ?: JSONArray()
            val combined = linkedMapOf<String, ParsedFood>()
            for (i in 0 until meals.length()) {
                val mealFoods = meals.optJSONObject(i)?.optJSONArray("foods") ?: JSONArray()
                for (j in 0 until mealFoods.length()) {
                    val food = mealFoods.optJSONObject(j) ?: continue
                    val name = food.optString("name").trim()
                    if (name.isBlank()) continue
                    val key = name.lowercase()
                    val amount = quantity(food, "quantity", food.optString("unit"))
                    val old = combined[key]
                    combined[key] = ParsedFood(name, listOf(old?.daily, amount).filter { !it.isNullOrBlank() }.joinToString(" + "), "", 0, 0.0, food.optString("category").ifBlank { "Other" })
                }
            }
            foods += combined.values
        }
        return ParsedPlan(days, foods)
    }

    private fun quantity(obj: JSONObject, key: String, unit: String): String {
        val value = obj.opt(key)
        if (value == null || value == JSONObject.NULL) return ""
        return listOf(value.toString(), unit).filter { it.isNotBlank() }.joinToString(" ")
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { opt(it)?.takeUnless { v -> v == JSONObject.NULL }?.toString()?.takeIf { it.isNotBlank() } }
    }

    private fun parseLegacyText(text: String): ParsedPlan {
        val days = mutableListOf<ParsedDay>()
        val foods = mutableListOf<ParsedFood>()
        var section = Section.WORKOUTS
        var dayIdx = -1
        var split = ""
        var exs = mutableListOf<ParsedExercise>()
        fun flush() {
            if (dayIdx >= 0) days += ParsedDay(dayIdx + 1, exs.toList(), split.ifBlank { if (exs.isEmpty()) "Rest" else "Workout" })
            dayIdx = -1; split = ""; exs = mutableListOf()
        }
        for (raw in text.lines()) {
            var line = raw.trim().replace("**", "").replace("`", "").trim().trimStart('#').trim()
            if (line.isEmpty()) continue
            val header = line.trim('[', ']', ':', ' ').lowercase()
            if (header.startsWith("gymday plan")) continue
            if (header in listOf("workouts", "workout", "workout plan")) { flush(); section = Section.WORKOUTS; continue }
            if (header in listOf("nutrition", "nutrition plan", "shopping list")) { flush(); section = Section.NUTRITION; continue }
            if (section == Section.NUTRITION) {
                parseFood(bulletRegex.find(line)?.groupValues?.get(1) ?: line)?.let { foods += it }
                continue
            }
            val bullet = bulletRegex.find(line)
            if (bullet == null) {
                val match = dayRegex.find(line)
                if (match != null) {
                    flush(); dayIdx = dayPrefixes.indexOf(match.groupValues[1].lowercase())
                    val rest = match.groupValues[2].trim()
                    if (rest.isNotEmpty()) {
                        if (setsRepsRegex.containsMatchIn(rest)) rest.split(",").forEach { parseExercise(it)?.let(exs::add) }
                        else split = rest
                    }
                }
            } else if (dayIdx >= 0) parseExercise(bullet.groupValues[1])?.let(exs::add)
        }
        flush()
        return ParsedPlan(days, foods)
    }

    private fun parseExercise(body: String): ParsedExercise? {
        val parts = body.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return null
        var name = parts[0]; var sets = 3; var reps = "8-12"; var gotSets = false
        var weight = ""; var muscles = ""; var steps = ""; var notes = ""; var media: String? = null
        fun applySets(m: MatchResult) { sets = m.groupValues[1].toIntOrNull() ?: 3; reps = m.groupValues[2].replace(" ", "").replace("–", "-"); gotSets = true }
        setsRepsRegex.find(name)?.let { applySets(it); name = name.removeRange(it.range).trim().trimEnd('-', ':', ' ').trim() }
        for (part in parts.drop(1)) {
            val match = keyRegex.find(part)
            if (match != null) {
                val value = match.groupValues[2].trim()
                when (match.groupValues[1].lowercase()) {
                    "weight" -> weight = value
                    "muscle", "muscles" -> muscles = value
                    "step", "steps" -> steps = value.split(';', '>').map { it.trim() }.filter { it.isNotEmpty() }.joinToString("|")
                    "note", "notes" -> notes = value
                    "image", "gif", "media", "photo", "url", "link" -> if (value.startsWith("http")) media = value
                }
            } else if (part.startsWith("http")) media = part
            else if (!gotSets) setsRepsRegex.find(part)?.let(::applySets)
        }
        return if (name.isBlank()) null else ParsedExercise(name, sets, reps, weight, muscles, steps, notes, media)
    }

    private fun parseFood(body: String): ParsedFood? {
        val parts = body.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 2) return null
        val fields = mutableMapOf<String, String>()
        for (part in parts.drop(1)) keyRegex.find(part)?.let { fields[it.groupValues[1].lowercase()] = it.groupValues[2].trim() }
        val kcal = (fields["kcal"] ?: fields["calories"])?.let { intRegex.find(it)?.value?.toIntOrNull() } ?: 0
        val protein = fields["protein"]?.let { decimalRegex.find(it)?.value?.toDoubleOrNull() } ?: 0.0
        return ParsedFood(parts[0], fields["daily"] ?: "", fields["weekly"] ?: "", kcal, protein, fields["category"] ?: "Other")
    }
}
