package com.tanvirts.turja.openagent.core.common.model

data class SecretRef(
    val id: String,
    val profileId: String,
    val alias: String,
    val encryptedBlob: ByteArray,
    val createdAt: java.time.Instant = java.time.Instant.now(),
    val updatedAt: java.time.Instant = java.time.Instant.now()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SecretRef) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
