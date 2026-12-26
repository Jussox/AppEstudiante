package cl.jussox.appestudiante.domain.usecase
import cl.jussox.appestudiante.domain.model.Evaluation
import cl.jussox.appestudiante.domain.repository.EvaluationRepository
import kotlinx.coroutines.flow.Flow
class ObserveEvaluationsUseCase(private val repository: EvaluationRepository) { operator fun invoke(subjectId: Long): Flow<List<Evaluation>> = repository.observeForSubject(subjectId) }
class SaveEvaluationUseCase(private val repository: EvaluationRepository) { suspend operator fun invoke(evaluation: Evaluation) = repository.save(evaluation) }
class DeleteEvaluationUseCase(private val repository: EvaluationRepository) { suspend operator fun invoke(evaluation: Evaluation) = repository.delete(evaluation) }
