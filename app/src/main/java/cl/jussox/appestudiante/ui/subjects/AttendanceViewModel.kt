package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.domain.model.AttendanceRecord
import cl.jussox.appestudiante.domain.repository.AttendanceConfig
import cl.jussox.appestudiante.domain.repository.AttendanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class AttendanceViewModel(private val subjectId: Long, private val repository: AttendanceRepository) : ViewModel() {
 val records = repository.observeRecords(subjectId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
 val config = repository.observeConfig(subjectId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
 fun saveRecord(record: AttendanceRecord) { viewModelScope.launch { repository.saveRecord(record) } }
 fun deleteRecord(record: AttendanceRecord) { viewModelScope.launch { repository.deleteRecord(record) } }
 fun saveConfig(minimum: Double, held: Int, total: Int, cutoff: String) { viewModelScope.launch { repository.saveConfig(AttendanceConfig(subjectId,minimum,held,total,cutoff)) } }
}
class AttendanceViewModelFactory(private val subjectId: Long, private val repository: AttendanceRepository) : ViewModelProvider.Factory {
 @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T = AttendanceViewModel(subjectId,repository) as T
}
