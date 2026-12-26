package cl.jussox.appestudiante.domain.model
data class Evaluation(val id: Long = 0, val subjectId: Long, val name: String, val weight: Double, val grade: Double? = null, val notes: String = "")
