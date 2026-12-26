package cl.jussox.appestudiante.domain.repository
import cl.jussox.appestudiante.domain.model.Evaluation
import kotlinx.coroutines.flow.Flow
interface EvaluationRepository {
 fun observeForSubject(subjectId: Long): Flow<List<Evaluation>>
 suspend fun save(evaluation: Evaluation)
 suspend fun delete(evaluation: Evaluation)
}
