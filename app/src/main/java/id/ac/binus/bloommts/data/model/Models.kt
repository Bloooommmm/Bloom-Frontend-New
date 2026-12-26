
package id.ac.binus.bloommts.data.model

import java.time.LocalDate

data class UserProfile(
    val id: String,
    val nickname: String,
    val email: String,
    val lastPeriodStart: LocalDate? = null,
    val hasStartedPeriod: Boolean? = null,
    val usualPeriodLength: Int? = null,
    val onboardingCompleted: Boolean = false
)

data class PeriodRecord(
    val id: String,
    val startDate: LocalDate,
    val endDate: LocalDate? = null
)

data class DailyLog(
    val date: LocalDate,
    val flow: Flow? = null,
    val moods: Set<Mood> = emptySet(),
    val symptoms: Set<Symptom> = emptySet(),
    val note: String = ""
) {
    val hasDailyLog: Boolean
        get() = flow != null || moods.isNotEmpty() ||
                symptoms.isNotEmpty() ||
                note.isNotBlank()
}

enum class Flow {
    LIGHT,
    MEDIUM,
    HEAVY
}

enum class Mood {
    HAPPY,
    CALM,
    SAD,
    ANGRY,
    WORRIED
}

enum class Symptom {
    CRAMPS,
    HEADACHE,
    FATIGUE,
    BLOATING,
    ACNE
}
