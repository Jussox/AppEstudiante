package cl.jussox.appestudiante.domain.model
data class AttendanceRecord(val id: Long = 0, val subjectId: Long, val date: String, val status: String, val note: String = "")
