package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName="material_files", foreignKeys=[ForeignKey(entity=SubjectEntity::class,parentColumns=["id"],childColumns=["subjectId"],onDelete=ForeignKey.CASCADE)],indices=[Index("subjectId")])
data class MaterialFileEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val subjectId:Long,val name:String,val mimeType:String,val uri:String,val addedAt:Long=System.currentTimeMillis())
