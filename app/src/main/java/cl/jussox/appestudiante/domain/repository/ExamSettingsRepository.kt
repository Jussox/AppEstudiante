package cl.jussox.appestudiante.domain.repository

import cl.jussox.appestudiante.domain.model.ExamSettings
import kotlinx.coroutines.flow.Flow

interface ExamSettingsRepository {
    fun observe(subjectId: Long): Flow<ExamSettings?>
    suspend fun save(settings: ExamSettings)
}
