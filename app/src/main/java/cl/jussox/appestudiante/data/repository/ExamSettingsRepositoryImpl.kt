package cl.jussox.appestudiante.data.repository

import cl.jussox.appestudiante.data.local.dao.ExamSettingsDao
import cl.jussox.appestudiante.data.local.entity.ExamSettingsEntity
import cl.jussox.appestudiante.domain.model.ExamSettings
import cl.jussox.appestudiante.domain.repository.ExamSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExamSettingsRepositoryImpl(private val dao: ExamSettingsDao) : ExamSettingsRepository {
    override fun observe(subjectId: Long): Flow<ExamSettings?> =
        dao.observe(subjectId).map { it?.toDomain() }

    override suspend fun save(settings: ExamSettings) {
        dao.save(ExamSettingsEntity.fromDomain(settings))
    }
}
