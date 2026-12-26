package cl.jussox.appestudiante.data.repository
import cl.jussox.appestudiante.data.local.dao.EvaluationDao
import cl.jussox.appestudiante.data.local.entity.EvaluationEntity
import cl.jussox.appestudiante.domain.model.Evaluation
import cl.jussox.appestudiante.domain.repository.EvaluationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
class EvaluationRepositoryImpl(private val dao: EvaluationDao) : EvaluationRepository {
 override fun observeForSubject(subjectId: Long): Flow<List<Evaluation>> = dao.observeForSubject(subjectId).map { list -> list.map { it.toDomain() } }
 override suspend fun save(evaluation: Evaluation) { val entity = EvaluationEntity.fromDomain(evaluation); if (evaluation.id == 0L) dao.insert(entity) else dao.update(entity) }
 override suspend fun delete(evaluation: Evaluation) { dao.delete(EvaluationEntity.fromDomain(evaluation)) }
}
