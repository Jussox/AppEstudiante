package cl.jussox.appestudiante.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.jussox.appestudiante.data.local.dao.EvaluationDao
import cl.jussox.appestudiante.data.local.dao.SubjectDao
import cl.jussox.appestudiante.data.local.entity.EvaluationEntity
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
@Database(entities = [SubjectEntity::class, EvaluationEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
 abstract fun subjectDao(): SubjectDao
 abstract fun evaluationDao(): EvaluationDao
 companion object {
  @Volatile private var INSTANCE: AppDatabase? = null
  private val MIGRATION_1_2 = object : Migration(1, 2) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("""CREATE TABLE IF NOT EXISTS evaluations (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, name TEXT NOT NULL, weight REAL NOT NULL, grade REAL, notes TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_evaluations_subjectId ON evaluations(subjectId)")
   }
  }
  fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
   INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "app_estudiante.db").addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
  }
 }
}
