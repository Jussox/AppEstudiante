package cl.jussox.appestudiante.data.repository
import cl.jussox.appestudiante.data.local.dao.AttendanceDao
import cl.jussox.appestudiante.data.local.entity.AttendanceConfigEntity
import cl.jussox.appestudiante.data.local.entity.AttendanceRecordEntity
import cl.jussox.appestudiante.domain.model.AttendanceRecord
import cl.jussox.appestudiante.domain.repository.AttendanceConfig
import cl.jussox.appestudiante.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
class AttendanceRepositoryImpl(private val dao: AttendanceDao) : AttendanceRepository {
 override fun observeRecords(subjectId: Long): Flow<List<AttendanceRecord>> = dao.observeRecords(subjectId).map { rows -> rows.map { it.toDomain() } }
 override fun observeConfig(subjectId: Long): Flow<AttendanceConfig?> = dao.observeConfig(subjectId).map { it?.let { c -> AttendanceConfig(c.subjectId,c.minimumPercent,c.classesHeld,c.totalClasses,c.cutoffDate) } }
 override suspend fun saveRecord(record: AttendanceRecord) { dao.saveRecord(AttendanceRecordEntity.fromDomain(record)) }
 override suspend fun deleteRecord(record: AttendanceRecord) { dao.deleteRecord(AttendanceRecordEntity.fromDomain(record)) }
 override suspend fun saveConfig(config: AttendanceConfig) { dao.saveConfig(AttendanceConfigEntity(config.subjectId,config.minimumPercent,config.classesHeld,config.totalClasses,config.cutoffDate)) }
}
