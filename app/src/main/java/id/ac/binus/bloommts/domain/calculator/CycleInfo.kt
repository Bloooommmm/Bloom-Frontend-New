package id.ac.binus.bloommts.domain.calculator

import java.time.LocalDate

data class CycleInfo(
    val lastPeriodStart: LocalDate?,
    val averageCycleLength: Int?,
    val cycleLengths: List<Int>,
    val prediction: Prediction?
)