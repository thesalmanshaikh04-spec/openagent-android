package com.tanvirts.turja.openagent.core.database.migration

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented migration test — verifies v1 → v2 produces a usable v2 schema
 * and that pre-existing v1 rows survive the migration.
 *
 * Requires a real device or emulator (uses FrameworkSQLiteOpenHelperFactory).
 * Run with `./gradlew :core:database:connectedDebugAndroidTest`.
 */
class Migration1To2Test {

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = InstrumentationRegistry.getInstrumentation(),
        databaseClass = com.tanvirts.turja.openagent.core.database.AppDatabase::class.java,
        openFactory = FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migrate1To2_preservesSessionsAndAddsColumns() {
        helper.createDatabase(DB_NAME, 1).apply {
            execSQL(
                """
                INSERT INTO workspaces (id, name, description, created_at, updated_at)
                VALUES ('w1', 'Test', null, 0, 0)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO research_sessions
                    (id, workspace_id, conversation_id, query, status, created_at, updated_at)
                VALUES
                    ('s1', 'w1', null, 'old query', 'COMPLETE', 1, 2)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO research_sources
                    (id, research_session_id, url, title, domain, snippet,
                     extracted_text_path, score, selected, fetched_at)
                VALUES
                    ('src1', 's1', 'https://x', 'X', 'x', 'snip',
                     'research://s1/src1', 0.5, 1, 100)
                """.trimIndent()
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 2, true, MIGRATION_1_2)

        // The session row is preserved.
        val sessionCursor = db.query("SELECT id, query, summary FROM research_sessions WHERE id = 's1'")
        assertTrue(sessionCursor.moveToFirst())
        assertEquals("s1", sessionCursor.getString(0))
        assertEquals("old query", sessionCursor.getString(1))
        // New summary column is null on migrated rows.
        assertTrue(sessionCursor.isNull(2))
        sessionCursor.close()

        // The source row is preserved; extracted_text is null until re-fetched.
        val sourceCursor = db.query(
            "SELECT url, extracted_text, og_image_url, round FROM research_sources WHERE id = 'src1'"
        )
        assertTrue(sourceCursor.moveToFirst())
        assertEquals("https://x", sourceCursor.getString(0))
        assertTrue(sourceCursor.isNull(1)) // extracted_text
        assertTrue(sourceCursor.isNull(2)) // og_image_url
        assertEquals(0, sourceCursor.getInt(3)) // round default 0
        sourceCursor.close()

        // The new findings table exists and is empty.
        val findingsCursor = db.query("SELECT COUNT(*) FROM research_findings")
        assertTrue(findingsCursor.moveToFirst())
        assertEquals(0, findingsCursor.getInt(0))
        findingsCursor.close()

        db.close()
    }

    private companion object {
        const val DB_NAME = "openagent.db"
    }
}
