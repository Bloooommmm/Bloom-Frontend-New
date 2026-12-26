package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.*
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

private fun JSONObject.date(key: String) = LocalDate.parse(getString(key).take(10))

internal fun JSONObject.profile() = UserProfile(
    id = getString("id"),
    email = getString("email"),
    nickname = if (isNull("nickname")) "" else getString("nickname"),
    hasStartedPeriod = if (isNull("hasStartedPeriod")) null else getBoolean("hasStartedPeriod"),
    usualPeriodLength = if (isNull("usualPeriodLength")) null else getInt("usualPeriodLength"),
    lastPeriodStart = if (isNull("lastPeriodStart")) null else date("lastPeriodStart"),
    onboardingCompleted = getBoolean("onboardingCompleted")
)

internal fun UserProfile.payload() = JSONObject()
    .put("nickname", nickname.trim())
    .put("hasStartedPeriod", hasStartedPeriod ?: JSONObject.NULL)
    .put("usualPeriodLength", usualPeriodLength ?: JSONObject.NULL)
    .put("lastPeriodStart", lastPeriodStart?.toString() ?: JSONObject.NULL)

internal fun JSONObject.period() = PeriodRecord(
    getString("id"), date("startDate"), if (isNull("endDate")) null else date("endDate")
)

internal fun JSONArray.objects() = List(length()) { getJSONObject(it) }

private inline fun <reified T : Enum<T>> JSONArray.enums() =
    List(length()) { enumValueOf<T>(getString(it)) }.toSet()

internal fun JSONObject.log() = DailyLog(
    date("date"),
    if (isNull("flow")) null else Flow.valueOf(getString("flow")),
    getJSONArray("moods").enums<Mood>(),
    getJSONArray("symptoms").enums<Symptom>(),
    getString("note")
)

internal fun DailyLog.payload() = JSONObject()
    .put("date", date.toString())
    .put("flow", flow?.name ?: JSONObject.NULL)
    .put("moods", JSONArray(moods.map { it.name }))
    .put("symptoms", JSONArray(symptoms.map { it.name }))
    .put("note", note)

internal fun JSONObject.lesson(): LearnArticle {
    val slug = getString("slug")
    val category = LearnCategory.entries.firstOrNull { it.name == optString("category") } ?: when {
        "first-period" in slug -> LearnCategory.PERIOD_BASICS
        "mood" in slug || "cramp" in slug -> LearnCategory.BODY_FEELINGS
        "fatigue" in slug || "crav" in slug -> LearnCategory.SELF_CARE
        else -> LearnCategory.MY_CYCLE
    }
    val text = getString("content").replace(Regex("(?m)^## +"), "").trim()
    val description = optString("description").takeUnless { isNull("description") || it.isBlank() }
    val summary = description ?: if ('\n' in text) text.substringBefore('\n') else getString("title")
    val body = if (description != null) text else text.substringAfter('\n', text).trim()
    val source = optString("sourceUrl").takeIf { it.startsWith("https://", ignoreCase = true) }.orEmpty()
    return LearnArticle(getString("id"), getString("title"), summary, category, body, source)
}
