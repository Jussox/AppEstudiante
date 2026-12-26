package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
@Entity(tableName = "attendance_config", foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE)])
data class AttendanceConfigEntity(@PrimaryKey val subjectId: Long, val minimumPercent: Double = 70.0, val classesHeld: Int = 0, val totalClasses: Int = 0, val cutoffDate: String = "")
