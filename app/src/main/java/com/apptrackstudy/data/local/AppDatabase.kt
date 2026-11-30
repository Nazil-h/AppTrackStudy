package com.apptrackstudy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.apptrackstudy.data.local.dao.AssignmentDao
import com.apptrackstudy.data.local.dao.SubjectDao
import com.apptrackstudy.data.local.dao.SubTopicDao
import com.apptrackstudy.data.local.dao.TaskDao
import com.apptrackstudy.data.local.entity.AssignmentEntity
import com.apptrackstudy.data.local.entity.SubjectEntity
import com.apptrackstudy.data.local.entity.SubTopicEntity
import com.apptrackstudy.data.local.entity.TaskEntity

/**
 * Room Database utama untuk Jejak Ilmu.
 * Menyimpan seluruh struktur data hierarkis Subject -> SubTopic -> Task serta Assignment (Tugas).
 */
@Database(
    entities = [
        SubjectEntity::class,
        SubTopicEntity::class,
        TaskEntity::class,
        AssignmentEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun subTopicDao(): SubTopicDao
    abstract fun taskDao(): TaskDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        const val DATABASE_NAME = "jejak_ilmu.db"

        /**
         * Migrasi dari versi 1 ke versi 2:
         * Menambahkan tabel `assignments` untuk Tab Tugas tanpa menghapus data materi sebelumnya.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assignments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `deadline` INTEGER NOT NULL,
                        `isDone` INTEGER NOT NULL,
                        `doneAt` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migrasi dari versi 2 ke versi 3:
         * Menambahkan index pada `assignments` dan `tasks` untuk mempercepat query deadline dan statistik.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensurePerformanceIndices(db)
            }
        }

        /**
         * Migrasi dari versi 3 ke versi 4:
         * Memastikan index performa terbuat apabila database perangkat sudah berada di versi 3 dengan skema lama.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensurePerformanceIndices(db)
            }
        }

        /**
         * Migrasi dari versi 4 ke versi 5:
         * No-op - memaksa Room memperbarui identity_hash di room_master_table ke hash skema terbaru.
         * Diperlukan karena device yang sudah di versi 4 masih menyimpan hash skema lama
         * sebelum penambahan index (hash: 25dd10c96fc2cd011648c0021f8594c6).
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensurePerformanceIndices(db)
            }
        }

        /**
         * Migrasi dari versi 5 ke versi 6:
         * Menghapus index legacy `index_tasks_isDone` yang digantikan oleh composite index
         * `index_tasks_isDone_doneAt`, sehingga validasi skema Room pada upgrade/backup restore sukses.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensurePerformanceIndices(db)
            }
        }

        private fun ensurePerformanceIndices(db: SupportSQLiteDatabase) {
            db.execSQL("DROP INDEX IF EXISTS `index_tasks_isDone`")
            db.execSQL("DROP INDEX IF EXISTS `index_assignments_isDone`")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sub_topics_subjectId` ON `sub_topics` (`subjectId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tasks_subTopicId` ON `tasks` (`subTopicId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignments_isDone_deadline` ON `assignments` (`isDone`, `deadline`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_assignments_deadline` ON `assignments` (`deadline`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tasks_isDone_doneAt` ON `tasks` (`isDone`, `doneAt`)"
            )
        }
    }
}
