package cl.jussox.appestudiante.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.jussox.appestudiante.data.local.dao.SubjectDao
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
@Database(entities = [SubjectEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "app_estudiante.db")
                .build().also { INSTANCE = it }
        }
    }
}
