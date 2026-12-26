package cl.jussox.appestudiante.ui.subjects
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.jussox.appestudiante.data.local.dao.MaterialDao
import cl.jussox.appestudiante.data.local.entity.MaterialFileEntity
import cl.jussox.appestudiante.data.local.entity.StudyNoteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class MaterialViewModel(private val subjectId:Long, private val dao:MaterialDao):ViewModel(){
 val files=dao.observeFiles(subjectId).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val notes=dao.observeNotes(subjectId).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 fun addFile(name:String,mime:String,uri:String){viewModelScope.launch{dao.addFile(MaterialFileEntity(subjectId=subjectId,name=name,mimeType=mime,uri=uri))}}
 fun deleteFile(file:MaterialFileEntity){viewModelScope.launch{dao.deleteFile(file)}}
 fun saveNote(note:StudyNoteEntity){viewModelScope.launch{dao.saveNote(note)}}
 fun deleteNote(note:StudyNoteEntity){viewModelScope.launch{dao.deleteNote(note)}}
}
class MaterialViewModelFactory(private val subjectId:Long,private val dao:MaterialDao):ViewModelProvider.Factory{
 @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(modelClass:Class<T>):T=MaterialViewModel(subjectId,dao) as T
}
