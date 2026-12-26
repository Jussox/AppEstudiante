package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.jussox.appestudiante.domain.usecase.DeleteEvaluationUseCase
import cl.jussox.appestudiante.domain.usecase.ObserveEvaluationsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveEvaluationUseCase
class EvaluationsViewModelFactory(private val subjectId: Long, private val observe: ObserveEvaluationsUseCase, private val save: SaveEvaluationUseCase, private val delete: DeleteEvaluationUseCase) : ViewModelProvider.Factory {
 @Suppress("UNCHECKED_CAST")
 override fun <T : ViewModel> create(modelClass: Class<T>): T {
  if (modelClass.isAssignableFrom(EvaluationsViewModel::class.java)) return EvaluationsViewModel(subjectId, observe, save, delete) as T
  throw IllegalArgumentException("Unknown ViewModel class")
 }
}
