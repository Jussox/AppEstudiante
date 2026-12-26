package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.domain.usecase.DeleteSubjectUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveSubjectsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveSubjectUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class SubjectsViewModel(observe: ObserveSubjectsUseCase, private val save: SaveSubjectUseCase, private val delete: DeleteSubjectUseCase) : ViewModel() {
    val subjects = observe().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(subject: Subject) { viewModelScope.launch { save.invoke(subject) } }
    fun delete(subject: Subject) { viewModelScope.launch { delete.invoke(subject) } }
}
