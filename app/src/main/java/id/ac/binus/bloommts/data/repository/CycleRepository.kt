
package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.Flow
import id.ac.binus.bloommts.data.model.Mood
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.data.model.Symptom
import id.ac.binus.bloommts.data.model.UserProfile

import java.time.LocalDate
import java.util.UUID

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface CycleRepository {

    val profile: StateFlow<UserProfile?>

    val periods: StateFlow<List<PeriodRecord>>

    val logs: StateFlow<Map<LocalDate, DailyLog>>

    fun saveProfile(profile: UserProfile)

    fun startPeriod(date: LocalDate)

    fun endPeriod(date: LocalDate)

    fun saveLog(log: DailyLog)

    fun clearAll()
}

class InMemoryCycleRepository(
    today: LocalDate = LocalDate.now()
) : CycleRepository {

    private val _profile = MutableStateFlow<UserProfile?>(
        UserProfile(
            id = "guest",
            nickname = "Alya",
            hasStartedPeriod = true,
            usualPeriodLength = 5,
            onboardingCompleted = true
        )
    )

    override val profile: StateFlow<UserProfile?> =
        _profile.asStateFlow()

    // Dummy period data relative to today
    private val _periods = MutableStateFlow(
        listOf(65L, 34L, 2L).map { daysAgo ->

            val start = today.minusDays(daysAgo)

            PeriodRecord(
                id = UUID.randomUUID().toString(),
                startDate = start,
                endDate = if (daysAgo > 5) {
                    start.plusDays(4)
                } else {
                    null
                }
            )
        }
    )

    override val periods: StateFlow<List<PeriodRecord>> =
        _periods.asStateFlow()

    // Dummy daily log
    private val _logs = MutableStateFlow(
        mapOf(
            today to DailyLog(
                date = today,
                flow = Flow.MEDIUM,
                moods = setOf(Mood.CALM),
                symptoms = setOf(Symptom.CRAMPS)
            )
        )
    )

    override val logs: StateFlow<Map<LocalDate, DailyLog>> =
        _logs.asStateFlow()

    override fun saveProfile(profile: UserProfile) {
        _profile.value = profile
    }

    override fun startPeriod(date: LocalDate) {
        _periods.update { list ->
            val overlaps = list.any { period ->
                if (period.endDate == null) {
                    date >= period.startDate
                } else {
                    date in period.startDate..period.endDate
                }
            }

            if (overlaps) {
                list
            } else {
                list + PeriodRecord(
                    id = UUID.randomUUID().toString(),
                    startDate = date
                )
            }
        }
    }

    override fun endPeriod(date: LocalDate) {
        _periods.update { list ->
            val activePeriod = list
                .filter {
                    it.endDate == null && date >= it.startDate
                }
                .maxByOrNull { it.startDate }

            if (activePeriod == null) {
                list
            } else {
                list.map { period ->
                    if (period.id == activePeriod.id) {
                        period.copy(endDate = date)
                    } else {
                        period
                    }
                }
            }
        }
    }

    override fun saveLog(log: DailyLog) {
        _logs.update { currentLogs ->
            currentLogs + (log.date to log)
        }
    }

    override fun clearAll() {
        _profile.value = null
        _periods.value = emptyList()
        _logs.value = emptyMap()
    }
}
