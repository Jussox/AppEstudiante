package cl.jussox.appestudiante.data.local.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.jussox.appestudiante.domain.model.Subject
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val code: String, val professor: String,
    val section: String, val semester: String, val schedule: String, val notes: String
) {
    fun toDomain() = Subject(id, name, code, professor, section, semester, schedule, notes)
    companion object {
        fun fromDomain(s: Subject) = SubjectEntity(s.id, s.name, s.code, s.professor, s.section, s.semester, s.schedule, s.notes)
    }
}
