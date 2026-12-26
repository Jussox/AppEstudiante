package cl.jussox.appestudiante.data.repository
import cl.jussox.appestudiante.data.local.dao.SubjectDao
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
class SubjectRepositoryImpl(private val dao: SubjectDao) : SubjectRepository {
    override fun observeSubjects(): Flow<List<Subject>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }
    override suspend fun saveSubject(subject: Subject) {
        val entity = SubjectEntity.fromDomain(subject)
        if (subject.id == 0L) dao.insert(entity) else dao.update(entity)
    }
    override suspend fun deleteSubject(subject: Subject) { dao.delete(SubjectEntity.fromDomain(subject)) }
}
