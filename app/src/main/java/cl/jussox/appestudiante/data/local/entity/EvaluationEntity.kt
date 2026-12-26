package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cl.jussox.appestudiante.domain.model.Evaluation
@Entity(tableName = "evaluations", foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE)], indices = [Index("subjectId")])
data class EvaluationEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val subjectId: Long, val name: String, val weight: Double, val grade: Double?, val notes: String) {
 fun toDomain() = Evaluation(id, subjectId, name, weight, grade, notes)
 companion object { fun fromDomain(e: Evaluation) = EvaluationEntity(e.id, e.subjectId, e.name, e.weight, e.grade, e.notes) }
}
