package cl.jussox.appestudiante.data.local.dao
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.jussox.appestudiante.data.local.entity.EvaluationEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface EvaluationDao {
 @Query("SELECT * FROM evaluations WHERE subjectId = :subjectId ORDER BY id ASC") fun observeForSubject(subjectId: Long): Flow<List<EvaluationEntity>>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(evaluation: EvaluationEntity)
 @Update suspend fun update(evaluation: EvaluationEntity)
 @Delete suspend fun delete(evaluation: EvaluationEntity)
}
