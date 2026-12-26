package cl.jussox.appestudiante.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.data.local.dao.AcademicEventDao
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademicEventsViewModel(private val dao: AcademicEventDao) : ViewModel() {
    val events = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(event: AcademicEventEntity, onSaved: (AcademicEventEntity) -> Unit = {}) {
        viewModelScope.launch {
            val saved = if (event.id == 0L) {
                event.copy(id = dao.insert(event))
            } else {
                dao.update(event)
                event
            }
            onSaved(saved)
        }
    }

    fun delete(event: AcademicEventEntity) { viewModelScope.launch { dao.delete(event) } }
}

class AcademicEventsViewModelFactory(private val dao: AcademicEventDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = AcademicEventsViewModel(dao) as T
}
