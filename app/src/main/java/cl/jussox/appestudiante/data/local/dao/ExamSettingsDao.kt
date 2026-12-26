package cl.jussox.appestudiante.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.jussox.appestudiante.data.local.entity.ExamSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamSettingsDao {
    @Query("SELECT * FROM exam_settings WHERE subjectId = :subjectId")
    fun observe(subjectId: Long): Flow<ExamSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(settings: ExamSettingsEntity)
}
