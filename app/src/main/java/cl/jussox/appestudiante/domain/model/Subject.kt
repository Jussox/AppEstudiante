package cl.jussox.appestudiante.domain.model
data class Subject(val id: Long = 0, val name: String, val code: String = "", val professor: String = "", val section: String = "", val semester: String = "", val schedule: String = "", val notes: String = "")
