package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.domain.model.Evaluation
import cl.jussox.appestudiante.domain.usecase.DeleteEvaluationUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveEvaluationsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveEvaluationUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class EvaluationsViewModel(subjectId: Long, observe: ObserveEvaluationsUseCase, private val saveUseCase: SaveEvaluationUseCase, private val deleteUseCase: DeleteEvaluationUseCase) : ViewModel() {
 val evaluations = observe(subjectId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 fun save(evaluation: Evaluation) { viewModelScope.launch { saveUseCase(evaluation) } }
 fun delete(evaluation: Evaluation) { viewModelScope.launch { deleteUseCase(evaluation) } }
}
