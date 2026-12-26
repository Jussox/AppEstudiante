package cl.jussox.appestudiante.data.local.dao
import androidx.room.*
import cl.jussox.appestudiante.data.local.entity.AttendanceRecordEntity
import cl.jussox.appestudiante.data.local.entity.AttendanceConfigEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface AttendanceDao {
 @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId ORDER BY id DESC") fun observeRecords(subjectId: Long): Flow<List<AttendanceRecordEntity>>
 @Query("SELECT * FROM attendance_config WHERE subjectId = :subjectId") fun observeConfig(subjectId: Long): Flow<AttendanceConfigEntity?>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveRecord(record: AttendanceRecordEntity)
 @Delete suspend fun deleteRecord(record: AttendanceRecordEntity)
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveConfig(config: AttendanceConfigEntity)
}