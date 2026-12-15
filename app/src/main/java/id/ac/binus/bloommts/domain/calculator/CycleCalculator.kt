
package id.ac.binus.bloommts.domain.calculator

import id.ac.binus.bloommts.data.model.PeriodRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

enum class DayStatus {
    PERIOD,
    EXPECTED,
    PREP,
    NONE
}

data class Prediction(
    val averageCycleLength: Int,
    val earliestStartDate: LocalDate,
    val latestStartDate: LocalDate,
    val prepStartDate: LocalDate,
    val expectedPeriodEndDate: LocalDate
)

object CycleCalculator {

    private const val PREP_DAYS = 5L
    private const val DEFAULT_PERIOD_LENGTH = 5
    private const val MAX_PERIOD_LENGTH = 14
    private const val MAX_ONGOING_DAYS = 14L

    private const val MIN_CYCLE_LENGTH = 15L
    private const val MAX_CYCLE_LENGTH = 90L

    private const val MIN_MARGIN = 2
    private const val SINGLE_CYCLE_MARGIN = 4

    private const val HISTORY_SIZE = 6

    fun calculateCycleInfo(
        periods: List<PeriodRecord>,
        usualPeriodLength: Int? = null
    ): CycleInfo {
        val sortedPeriods = getValidPeriods(periods)
        val cycleLengths = getCycleLengths(sortedPeriods)

        val prediction = predictFromCycleLengths(
            sortedPeriods,
            cycleLengths,
            usualPeriodLength
        )

        return CycleInfo(
            lastPeriodStart = sortedPeriods.lastOrNull()?.startDate,
            averageCycleLength = cycleLengths
                .takeIf { it.isNotEmpty() }
                ?.average()
                ?.roundToInt(),
            cycleLengths = cycleLengths,
            prediction = prediction
        )
    }

    fun predict(
        periods: List<PeriodRecord>,
        usualPeriodLength: Int? = null
    ): Prediction? {
        val sortedPeriods = getValidPeriods(periods)
        val cycleLengths = getCycleLengths(sortedPeriods)

        return predictFromCycleLengths(
            sortedPeriods,
            cycleLengths,
            usualPeriodLength
        )
    }

    private fun predictFromCycleLengths(
        sortedPeriods: List<PeriodRecord>,
        cycleLengths: List<Int>,
        usualPeriodLength: Int?
    ): Prediction? {

        if (cycleLengths.isEmpty()) return null

        val averageCycleLength = cycleLengths
            .average()
            .roundToInt()

        val margin = if (cycleLengths.size == 1) {
            SINGLE_CYCLE_MARGIN
        } else {
            MIN_MARGIN
        }

        val shortestCycle = minOf(
            cycleLengths.min().toLong(),
            averageCycleLength.toLong() - margin
        ).coerceAtLeast(MIN_CYCLE_LENGTH)

        val longestCycle = maxOf(
            cycleLengths.max().toLong(),
            averageCycleLength.toLong() + margin
        ).coerceAtMost(MAX_CYCLE_LENGTH)

        val latestPeriodStart = sortedPeriods.last().startDate

        val earliestStartDate = latestPeriodStart.plusDays(shortestCycle)
        val latestStartDate = latestPeriodStart.plusDays(longestCycle)

        val periodLength = getPeriodLength(usualPeriodLength)

        val expectedPeriodEndDate = latestStartDate.plusDays(
            (periodLength - 1).toLong()
        )

        val prepStartDate = earliestStartDate.minusDays(PREP_DAYS)

        return Prediction(
            averageCycleLength = averageCycleLength,
            earliestStartDate = earliestStartDate,
            latestStartDate = latestStartDate,
            prepStartDate = prepStartDate,
            expectedPeriodEndDate = expectedPeriodEndDate
        )
    }

    fun calculateAverageCycleLength(
        periods: List<PeriodRecord>
    ): Int? {
        return getCycleLengths(getValidPeriods(periods))
            .takeIf { it.isNotEmpty() }
            ?.average()
            ?.roundToInt()
    }

    fun statusFor(
        date: LocalDate,
        periods: List<PeriodRecord>,
        today: LocalDate = LocalDate.now(),
        usualPeriodLength: Int? = null
    ): DayStatus {

        val sortedPeriods = getValidPeriods(periods)

        // 1. Actual recorded period
        val isActualPeriod = sortedPeriods.any { record ->
            if (record.endDate != null) {
                date >= record.startDate && date <= record.endDate
            } else {
                val cappedEnd = minOf(
                    today,
                    record.startDate.plusDays(MAX_ONGOING_DAYS - 1)
                )

                date >= record.startDate && date <= cappedEnd
            }
        }

        if (isActualPeriod) return DayStatus.PERIOD

        // 2. Remaining estimated days of an ongoing period
        val periodLength = getPeriodLength(usualPeriodLength)

        val remainingPeriod = sortedPeriods.any { record ->
            record.endDate == null &&
                    record.startDate <= today &&
                    date > today &&
                    date <= record.startDate.plusDays(
                (periodLength - 1).toLong()
            )
        }

        if (remainingPeriod) return DayStatus.EXPECTED

        // 3. Predicted next period
        val prediction = predict(
            periods = sortedPeriods,
            usualPeriodLength = periodLength
        ) ?: return DayStatus.NONE

        if (
            date >= prediction.earliestStartDate &&
            date <= prediction.expectedPeriodEndDate
        ) {
            return DayStatus.EXPECTED
        }

        // 4. Prep Window
        if (
            date >= prediction.prepStartDate &&
            date < prediction.earliestStartDate
        ) {
            return DayStatus.PREP
        }

        return DayStatus.NONE
    }

    private fun getCycleLengths(
        sortedPeriods: List<PeriodRecord>
    ): List<Int> {
        return sortedPeriods
            .zipWithNext { first, second ->
                ChronoUnit.DAYS.between(
                    first.startDate,
                    second.startDate
                )
            }
            .filter {
                it in MIN_CYCLE_LENGTH..MAX_CYCLE_LENGTH
            }
            .takeLast(HISTORY_SIZE)
            .map { it.toInt() }
    }

    private fun getPeriodLength(
        usualPeriodLength: Int?
    ): Int {
        return (usualPeriodLength ?: DEFAULT_PERIOD_LENGTH)
            .coerceIn(1, MAX_PERIOD_LENGTH)
    }

    private fun getValidPeriods(
        periods: List<PeriodRecord>
    ): List<PeriodRecord> {
        return periods
            .filter { record ->
                record.endDate == null ||
                        record.endDate >= record.startDate
            }
            .distinctBy { it.startDate }
            .sortedBy { it.startDate }
    }
}
