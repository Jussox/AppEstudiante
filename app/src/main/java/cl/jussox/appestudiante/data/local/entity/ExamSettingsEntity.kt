package cl.jussox.appestudiante.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import cl.jussox.appestudiante.domain.model.ExamSettings

@Entity(
    tableName = "exam_settings",
    foreignKeys = [ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ExamSettingsEntity(
    @PrimaryKey val subjectId: Long,
    val examWeight: Double,
    val examGrade: Double?,
    val targetFinalGrade: Double
) {
    fun toDomain() = ExamSettings(subjectId, examWeight, examGrade, targetFinalGrade)
    companion object {
        fun fromDomain(value: ExamSettings) = ExamSettingsEntity(value.subjectId, value.examWeight, value.examGrade, value.targetFinalGrade)
    }
}
