package cl.jussox.appestudiante.ui.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.jussox.appestudiante.domain.usecase.ObserveExamSettingsUseCase
import cl.jussox.appestudiante.domain.usecase.SaveExamSettingsUseCase

class ExamSettingsViewModelFactory(
    private val subjectId: Long,
    private val observe: ObserveExamSettingsUseCase,
    private val save: SaveExamSettingsUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExamSettingsViewModel::class.java)) {
            return ExamSettingsViewModel(subjectId, observe, save) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
