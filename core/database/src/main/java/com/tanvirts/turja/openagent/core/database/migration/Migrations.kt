package com.tanvirts.turja.openagent.core.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 → v2 migration. Additive only — no existing columns are dropped or
 * renamed, so the existing single-shot research pipeline keeps working.
 *
 * New columns on `research_sessions`:
 *   - summary TEXT NULL              (synthesized summary, persisted)
 *   - final_report_markdown TEXT NULL (reserved for Phase 4b iterative engine)
 *   - category TEXT NULL              (reserved for Phase 4b category detection)
 *   - total_rounds INTEGER NOT NULL DEFAULT 0
 *   - total_findings INTEGER NOT NULL DEFAULT 0
 *
 * New columns on `research_sources`:
 *   - extracted_text TEXT NULL       (REAL fetched content; replaces fake-URI
 *                                     extracted_text_path which is kept for
 *                                     backwards compat)
 *   - og_image_url TEXT NULL         (Open Graph hero image)
 *   - round INTEGER NOT NULL DEFAULT 0
 *
 * New table `research_findings`:
 *   - id TEXT PRIMARY KEY
 *   - research_session_id TEXT FK → research_sessions(id) ON DELETE CASCADE
 *   - url, title, snippet, extracted_text, score, round, created_at
 *
 * Bug being fixed by allowing summary + extracted_text to be persisted:
 * previously the synthesized summary was held only in-memory in
 * ResearchSessionViewModel and lost on process death; the fetched page
 * content was thrown away and replaced with a synthetic
 * `research://<sessionId>/<sourceId>` URI. Both made the source viewer
 * unusable and broke continuity.
 */
val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE research_sessions ADD COLUMN summary TEXT NULL")
        db.execSQL("ALTER TABLE research_sessions ADD COLUMN final_report_markdown TEXT NULL")
        db.execSQL("ALTER TABLE research_sessions ADD COLUMN category TEXT NULL")
        db.execSQL("ALTER TABLE research_sessions ADD COLUMN total_rounds INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE research_sessions ADD COLUMN total_findings INTEGER NOT NULL DEFAULT 0")

        db.execSQL("ALTER TABLE research_sources ADD COLUMN extracted_text TEXT NULL")
        db.execSQL("ALTER TABLE research_sources ADD COLUMN og_image_url TEXT NULL")
        db.execSQL("ALTER TABLE research_sources ADD COLUMN round INTEGER NOT NULL DEFAULT 0")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS research_findings (
                id TEXT NOT NULL PRIMARY KEY,
                research_session_id TEXT NOT NULL,
                url TEXT NOT NULL,
                title TEXT NOT NULL,
                snippet TEXT NOT NULL,
                extracted_text TEXT NULL,
                score REAL NULL,
                round INTEGER NOT NULL DEFAULT 1,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(research_session_id) REFERENCES research_sessions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_research_findings_research_session_id ON research_findings(research_session_id)")
    }
}
