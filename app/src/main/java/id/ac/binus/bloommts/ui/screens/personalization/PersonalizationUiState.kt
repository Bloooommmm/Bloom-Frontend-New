
package id.ac.binus.bloommts.ui.screens.personalization

import java.time.LocalDate

data class PersonalizationUiState(
    val currentStep: Int = 0,
    val nickname: String = "",
    val hasStartedPeriod: Boolean? = null,
    val lastPeriodStartDate: LocalDate? = null,
    val lastPeriodEndDate: LocalDate? = null,
    val usualPeriodLength: Int? = 5,
    val hasAnsweredPeriodJourney: Boolean = false
) {
    val totalSteps: Int
        get() = if (hasStartedPeriod == true) 4 else 2

    val isLastStep: Boolean
        get() = currentStep == totalSteps - 1
}
