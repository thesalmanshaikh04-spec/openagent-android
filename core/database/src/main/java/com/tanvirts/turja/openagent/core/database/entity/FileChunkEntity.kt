package com.tanvirts.turja.openagent.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "file_chunks",
    foreignKeys = [
        ForeignKey(
            entity = FileEntity::class,
            parentColumns = ["id"],
            childColumns = ["file_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("file_id")]
)
data class FileChunkEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "file_id")
    val fileId: String,
    @ColumnInfo(name = "chunk_index")
    val chunkIndex: Int,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "embedding_ref")
    val embeddingRef: String? = null,
    @ColumnInfo(name = "token_count")
    val tokenCount: Int? = null,
    @ColumnInfo(name = "page_number")
    val pageNumber: Int? = null,
    @ColumnInfo(name = "section_title")
    val sectionTitle: String? = null
)
