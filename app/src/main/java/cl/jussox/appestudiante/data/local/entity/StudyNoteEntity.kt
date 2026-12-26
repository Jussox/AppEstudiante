package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName="study_notes", foreignKeys=[ForeignKey(entity=SubjectEntity::class,parentColumns=["id"],childColumns=["subjectId"],onDelete=ForeignKey.CASCADE)],indices=[Index("subjectId")])
data class StudyNoteEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val subjectId:Long,val unit:String,val title:String,val content:String,val updatedAt:Long=System.currentTimeMillis())
