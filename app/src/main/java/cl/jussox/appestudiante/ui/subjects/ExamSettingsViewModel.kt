package cl.jussox.appestudiante.ui.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.domain.model.ExamSettings
import cl.jussox.appestudiante.domain.usecase.ObserveExamSettingsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveExamSettingsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamSettingsViewModel(
    subjectId: Long,
    observe: ObserveExamSettingsUseCase,
    private val saveUseCase: SaveExamSettingsUseCase
) : ViewModel() {
    val settings = observe(subjectId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun save(value: ExamSettings) { viewModelScope.launch { saveUseCase(value) } }
}
