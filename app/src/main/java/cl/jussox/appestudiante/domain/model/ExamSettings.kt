package cl.jussox.appestudiante.domain.model

data class ExamSettings(
    val subjectId: Long,
    val examWeight: Double = 30.0,
    val examGrade: Double? = null,
    val targetFinalGrade: Double = 4.0
)
