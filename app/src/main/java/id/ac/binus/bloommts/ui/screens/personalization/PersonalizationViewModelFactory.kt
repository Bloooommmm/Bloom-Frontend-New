package id.ac.binus.bloommts.ui.screens.personalization

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import id.ac.binus.bloommts.data.repository.CycleRepository

class PersonalizationViewModelFactory(
    private val repository: CycleRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PersonalizationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PersonalizationViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}