package com.example.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.NoticeCategory
import com.example.data.model.SocietyRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoticeRepositoryTest {

    private fun newRepository(context: Context): Pair<SocietyDatabase, SocietyRepository> {
        val db = Room.inMemoryDatabaseBuilder(context, SocietyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        return db to SocietyRepository(db.societyDao())
    }

    @Test
    fun `any resident or staff can post notices while only committee can pin`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val (db, repo) = newRepository(context)
        try {
            repo.saveUserProfile(
                societyName = "Shafi Homes Arcade",
                residentName = "Zubair Ahmed",
                unitLabel = "Tower A - 101",
                defaultMonthlyFee = 3500.0,
                activeRole = SocietyRole.RESIDENT
            ).getOrThrow()

            // Resident tries to post a pinned notice -> notice succeeds, but isPinned is forced false
            repo.createNotice(
                title = "Found car keys at lobby",
                content = "Black Honda key fob found near Tower A elevator.",
                category = NoticeCategory.GENERAL,
                author = "Zubair Ahmed",
                authorUnit = "Tower A - 101",
                isPinned = true
            ).getOrThrow()

            val residentNotices = repo.observeNotices().first()
            assertEquals(1, residentNotices.size)
            val postedByResident = residentNotices.single()
            assertEquals("Zubair Ahmed", postedByResident.author)
            assertEquals("Tower A - 101", postedByResident.authorUnit)
            assertEquals(SocietyRole.RESIDENT, postedByResident.authorRoleEnum)
            assertFalse(postedByResident.isPinned)

            // Resident cannot toggle pin on existing notice
            val pinResult = repo.toggleNoticePin(postedByResident.id, true)
            assertTrue(pinResult.isFailure)

            // Committee member can pin existing notice and post pinned notices
            repo.saveUserProfile(
                societyName = "Shafi Homes Arcade",
                residentName = "Tariq Mahmood",
                unitLabel = "Tower A - 401",
                defaultMonthlyFee = 3500.0,
                activeRole = SocietyRole.MANAGER
            ).getOrThrow()

            repo.toggleNoticePin(postedByResident.id, true).getOrThrow()
            repo.createNotice(
                title = "AGM Meeting Notice",
                content = "Annual General Meeting on Sunday at 11:00 AM in Community Hall.",
                category = NoticeCategory.EVENT,
                author = "Tariq Mahmood",
                authorUnit = "Tower A - 401",
                isPinned = true
            ).getOrThrow()

            val updatedNotices = repo.observeNotices().first()
            assertEquals(2, updatedNotices.size)
            assertTrue(updatedNotices.all { it.isPinned })
        } finally {
            db.close()
        }
    }

    @Test
    fun `only notice author or committee can delete a notice`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val (db, repo) = newRepository(context)
        try {
            // 1. Zubair (Resident) posts a notice
            repo.saveUserProfile(
                societyName = "Shafi Homes Arcade",
                residentName = "Zubair Ahmed",
                unitLabel = "Tower A - 101",
                defaultMonthlyFee = 3500.0,
                activeRole = SocietyRole.RESIDENT
            ).getOrThrow()

            repo.createNotice(
                title = "Parking slot swap request",
                content = "Looking to swap basement slot B-12 for this weekend.",
                category = NoticeCategory.GENERAL,
                author = "Zubair Ahmed",
                authorUnit = "Tower A - 101"
            ).getOrThrow()

            val zubairNotice = repo.observeNotices().first().single()

            // 2. Imran (another Resident) tries to delete Zubair's notice -> rejected
            repo.saveUserProfile(
                societyName = "Shafi Homes Arcade",
                residentName = "Imran Khan",
                unitLabel = "Tower A - 102",
                defaultMonthlyFee = 3500.0,
                activeRole = SocietyRole.RESIDENT
            ).getOrThrow()

            val unauthorizedDelete = repo.deleteNotice(zubairNotice.id)
            assertTrue(unauthorizedDelete.isFailure)
            assertEquals(1, repo.observeNotices().first().size)

            // 3. Imran posts his own notice and deletes his own notice -> allowed
            repo.createNotice(
                title = "Guest parking inquiry",
                content = "Relatives arriving tonight around 8 PM.",
                category = NoticeCategory.GENERAL,
                author = "Imran Khan",
                authorUnit = "Tower A - 102"
            ).getOrThrow()

            val imranNotice = repo.observeNotices().first().first { it.author == "Imran Khan" }
            repo.deleteNotice(imranNotice.id).getOrThrow()
            assertEquals(1, repo.observeNotices().first().size)

            // 4. Committee (MANAGER) can delete Zubair's notice
            repo.saveUserProfile(
                societyName = "Shafi Homes Arcade",
                residentName = "Tariq Mahmood",
                unitLabel = "Tower A - 401",
                defaultMonthlyFee = 3500.0,
                activeRole = SocietyRole.MANAGER
            ).getOrThrow()

            repo.deleteNotice(zubairNotice.id).getOrThrow()
            assertTrue(repo.observeNotices().first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `migration 3 to 4 adds authorUnit and authorRole defaults without losing notices`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = object : SupportSQLiteOpenHelper.Callback(3) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS notices (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "title TEXT NOT NULL, " +
                        "content TEXT NOT NULL, " +
                        "category TEXT NOT NULL, " +
                        "author TEXT NOT NULL, " +
                        "isPinned INTEGER NOT NULL, " +
                        "createdAtMillis INTEGER NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO notices (id, title, content, category, author, isPinned, createdAtMillis) " +
                        "VALUES ('n_legacy', 'Legacy Notice', 'Existing notice body', 'GENERAL', 'Managing Committee', 1, 1000)"
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(callback)
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        try {
            val db = helper.writableDatabase
            SocietyDatabase.MIGRATION_3_4.migrate(db)
            db.query("SELECT id, title, author, authorUnit, authorRole, isPinned FROM notices").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("n_legacy", cursor.getString(0))
                assertEquals("Legacy Notice", cursor.getString(1))
                assertEquals("Managing Committee", cursor.getString(2))
                assertEquals("", cursor.getString(3))
                assertEquals("RESIDENT", cursor.getString(4))
                assertEquals(1, cursor.getInt(5))
            }
        } finally {
            helper.close()
        }
    }
}
