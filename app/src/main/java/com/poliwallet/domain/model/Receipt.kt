package com.poliwallet.domain.model

import java.time.Instant

/**
 * Metadatos de un ticket asociado a un movimiento. La imagen vive en almacenamiento privado local
 * ([localUri]) y, después de sincronizar, en Storage privado ([storagePath]).
 */
data class Receipt(
    val id: String,
    val transactionId: String,
    val localUri: String,
    val storagePath: String?,
    val mimeType: String,
    val syncStatus: SyncStatus,
    val createdAt: Instant,
)
