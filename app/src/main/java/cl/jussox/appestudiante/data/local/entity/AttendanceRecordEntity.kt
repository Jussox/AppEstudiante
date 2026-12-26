package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cl.jussox.appestudiante.domain.model.AttendanceRecord
@Entity(tableName = "attendance_records", foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE)], indices = [Index("subjectId")])
data class AttendanceRecordEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val subjectId: Long, val date: String, val status: String, val note: String = "") {
 fun toDomain() = AttendanceRecord(id, subjectId, date, status, note)
 companion object { fun fromDomain(r: AttendanceRecord) = AttendanceRecordEntity(r.id, r.subjectId, r.date, r.status, r.note) }
}
