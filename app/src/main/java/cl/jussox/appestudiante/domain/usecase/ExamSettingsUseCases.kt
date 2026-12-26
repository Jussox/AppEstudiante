package cl.jussox.appestudiante.domain.usecase

import cl.jussox.appestudiante.domain.model.ExamSettings
import cl.jussox.appestudiante.domain.repository.ExamSettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveExamSettingsUseCase(private val repository: ExamSettingsRepository) {
    operator fun invoke(subjectId: Long): Flow<ExamSettings?> = repository.observe(subjectId)
}
class SaveExamSettingsUseCase(private val repository: ExamSettingsRepository) {
    suspend operator fun invoke(settings: ExamSettings) = repository.save(settings)
}
