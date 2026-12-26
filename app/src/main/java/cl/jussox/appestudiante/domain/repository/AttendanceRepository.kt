package cl.jussox.appestudiante.domain.repository
import cl.jussox.appestudiante.domain.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow
data class AttendanceConfig(val subjectId: Long, val minimumPercent: Double = 70.0, val classesHeld: Int = 0, val totalClasses: Int = 0, val cutoffDate: String = "")
interface AttendanceRepository {
 fun observeRecords(subjectId: Long): Flow<List<AttendanceRecord>>
 fun observeConfig(subjectId: Long): Flow<AttendanceConfig?>
 suspend fun saveRecord(record: AttendanceRecord)
 suspend fun deleteRecord(record: AttendanceRecord)
 suspend fun saveConfig(config: AttendanceConfig)
}
