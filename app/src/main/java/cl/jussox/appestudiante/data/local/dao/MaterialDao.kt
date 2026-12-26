package cl.jussox.appestudiante.data.local.dao
import androidx.room.*
import cl.jussox.appestudiante.data.local.entity.MaterialFileEntity
import cl.jussox.appestudiante.data.local.entity.StudyNoteEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface MaterialDao {
 @Query("SELECT * FROM material_files WHERE subjectId=:subjectId ORDER BY addedAt DESC") fun observeFiles(subjectId:Long):Flow<List<MaterialFileEntity>>
 @Insert suspend fun addFile(file:MaterialFileEntity)
 @Delete suspend fun deleteFile(file:MaterialFileEntity)
 @Query("SELECT * FROM study_notes WHERE subjectId=:subjectId ORDER BY unit COLLATE NOCASE, updatedAt DESC") fun observeNotes(subjectId:Long):Flow<List<StudyNoteEntity>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun saveNote(note:StudyNoteEntity)
 @Delete suspend fun deleteNote(note:StudyNoteEntity)
}
