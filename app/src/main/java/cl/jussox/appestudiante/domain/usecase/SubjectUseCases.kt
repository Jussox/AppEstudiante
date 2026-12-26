package cl.jussox.appestudiante.domain.usecase
import cl.jussox.appestudiante.domain.model.Subject
import cl.jussox.appestudiante.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
class ObserveSubjectsUseCase(private val repository: SubjectRepository) {
    operator fun invoke(): Flow<List<Subject>> = repository.observeSubjects()
}
class SaveSubjectUseCase(private val repository: SubjectRepository) {
    suspend operator fun invoke(subject: Subject) = repository.saveSubject(subject)
}
class DeleteSubjectUseCase(private val repository: SubjectRepository) {
    suspend operator fun invoke(subject: Subject) = repository.deleteSubject(subject)
}
