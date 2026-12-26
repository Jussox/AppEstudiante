package cl.jussox.appestudiante.domain.repository
import cl.jussox.appestudiante.domain.model.Subject
import kotlinx.coroutines.flow.Flow
interface SubjectRepository {
    fun observeSubjects(): Flow<List<Subject>>
    suspend fun saveSubject(subject: Subject)
    suspend fun deleteSubject(subject: Subject)
}
