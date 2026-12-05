package com.poliwallet.domain.repository

import com.poliwallet.domain.model.Receipt
import kotlinx.coroutines.flow.Flow

/**
 * CONTRATO FUTURO (fase de cámara/tickets: CameraX + Storage privado). Sin implementación en la fase 0/1.
 *
 * La imagen se guarda en almacenamiento privado local; en Room solo se guardan metadatos. La ruta
 * remota incluirá el id de usuario y el backend validará la propiedad antes de generar una URL temporal.
 */
interface ReceiptRepository {

    suspend fun attach(transactionId: String, localUri: String, mimeType: String): Receipt

    fun observeForTransaction(transactionId: String): Flow<List<Receipt>>
}
