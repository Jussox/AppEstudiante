package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.jussox.appestudiante.domain.usecase.DeleteSubjectUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveSubjectsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveSubjectUseCase
class SubjectsViewModelFactory(private val observe: ObserveSubjectsUseCase, private val save: SaveSubjectUseCase, private val delete: DeleteSubjectUseCase) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SubjectsViewModel::class.java)) return SubjectsViewModel(observe, save, delete) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
