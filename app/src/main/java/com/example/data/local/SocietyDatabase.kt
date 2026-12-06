package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        MaintenanceDueEntity::class,
        ContractorEntity::class,
        RepairTicketEntity::class,
        ScheduleEntryEntity::class,
        NoticeEntity::class,
        VisitorPassEntity::class,
        AmenityBookingEntity::class,
        SocietyPollEntity::class,
        DomesticHelperEntity::class,
        DirectoryEntryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SocietyDatabase : RoomDatabase() {
    abstract fun societyDao(): SocietyDao

    companion object {
        @Volatile
        private var INSTANCE: SocietyDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notices ADD COLUMN authorUnit TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE notices ADD COLUMN authorRole TEXT NOT NULL DEFAULT 'RESIDENT'")
            }
        }

        fun getInstance(context: Context): SocietyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SocietyDatabase::class.java,
                    "shafi_homes_arcade.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
