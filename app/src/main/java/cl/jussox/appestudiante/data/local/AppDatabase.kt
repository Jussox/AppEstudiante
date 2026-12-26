package cl.jussox.appestudiante.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.jussox.appestudiante.data.local.dao.AttendanceDao
import cl.jussox.appestudiante.data.local.entity.AttendanceRecordEntity
import cl.jussox.appestudiante.data.local.entity.AttendanceConfigEntity
import cl.jussox.appestudiante.data.local.dao.EvaluationDao
import cl.jussox.appestudiante.data.local.dao.ExamSettingsDao
import cl.jussox.appestudiante.data.local.dao.SubjectDao
import cl.jussox.appestudiante.data.local.entity.EvaluationEntity
import cl.jussox.appestudiante.data.local.entity.ExamSettingsEntity
import cl.jussox.appestudiante.data.local.entity.SubjectEntity
import cl.jussox.appestudiante.data.local.entity.MaterialFileEntity
import cl.jussox.appestudiante.data.local.entity.StudyNoteEntity
import cl.jussox.appestudiante.data.local.dao.MaterialDao
import cl.jussox.appestudiante.data.local.dao.AcademicEventDao
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
@Database(entities = [SubjectEntity::class, EvaluationEntity::class, ExamSettingsEntity::class, AttendanceRecordEntity::class, AttendanceConfigEntity::class, MaterialFileEntity::class, StudyNoteEntity::class, AcademicEventEntity::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
 abstract fun subjectDao(): SubjectDao
 abstract fun evaluationDao(): EvaluationDao
 abstract fun examSettingsDao(): ExamSettingsDao
 abstract fun attendanceDao(): AttendanceDao
 abstract fun materialDao(): MaterialDao
 abstract fun academicEventDao(): AcademicEventDao
 companion object {
  @Volatile private var INSTANCE: AppDatabase? = null
  private val MIGRATION_1_2 = object : Migration(1, 2) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("""CREATE TABLE IF NOT EXISTS evaluations (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, name TEXT NOT NULL, weight REAL NOT NULL, grade REAL, notes TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_evaluations_subjectId ON evaluations(subjectId)")
   }
  }
  private val MIGRATION_2_3 = object : Migration(2, 3) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("""CREATE TABLE IF NOT EXISTS exam_settings (subjectId INTEGER NOT NULL PRIMARY KEY, examWeight REAL NOT NULL, examGrade REAL, targetFinalGrade REAL NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
   }
  }
  private val MIGRATION_3_4 = object : Migration(3, 4) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("""CREATE TABLE IF NOT EXISTS attendance_records (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, date TEXT NOT NULL, status TEXT NOT NULL, note TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_attendance_records_subjectId ON attendance_records(subjectId)")
    db.execSQL("""CREATE TABLE IF NOT EXISTS attendance_config (subjectId INTEGER NOT NULL PRIMARY KEY, minimumPercent REAL NOT NULL, classesHeld INTEGER NOT NULL, totalClasses INTEGER NOT NULL, cutoffDate TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
   }
  }
  private val MIGRATION_4_5 = object : Migration(4, 5) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("""CREATE TABLE IF NOT EXISTS material_files (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, name TEXT NOT NULL, mimeType TEXT NOT NULL, uri TEXT NOT NULL, addedAt INTEGER NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_material_files_subjectId ON material_files(subjectId)")
    db.execSQL("""CREATE TABLE IF NOT EXISTS study_notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, unit TEXT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE CASCADE)""")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_study_notes_subjectId ON study_notes(subjectId)")
   }
  }
  private val MIGRATION_5_6 = object : Migration(5, 6) {
   override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("CREATE TABLE IF NOT EXISTS academic_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, type TEXT NOT NULL, subjectId INTEGER, date TEXT NOT NULL, time TEXT NOT NULL, notes TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON UPDATE NO ACTION ON DELETE SET NULL)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_academic_events_subjectId ON academic_events(subjectId)")
    db.execSQL("CREATE INDEX IF NOT EXISTS index_academic_events_date ON academic_events(date)")
   }
  }
  fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
   INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "app_estudiante.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6).build().also { INSTANCE = it }
  }
 }
}
