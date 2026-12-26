package cl.jussox.appestudiante.data.local.dao
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<SubjectEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity)
    @Update
    suspend fun update(subject: SubjectEntity)
    @Delete
    suspend fun delete(subject: SubjectEntity)
}
