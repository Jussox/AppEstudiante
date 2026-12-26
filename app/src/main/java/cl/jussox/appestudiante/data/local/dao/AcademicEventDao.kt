package cl.jussox.appestudiante.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicEventDao {
    @Query("SELECT * FROM academic_events ORDER BY date ASC, time ASC")
    fun observeAll(): Flow<List<AcademicEventEntity>>
    @Insert suspend fun insert(event: AcademicEventEntity): Long
    @Update suspend fun update(event: AcademicEventEntity)
    @Delete suspend fun delete(event: AcademicEventEntity)
}
