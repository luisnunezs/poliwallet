package com.poliwallet.domain.common

/** Genera identificadores únicos en el dispositivo (UUID v4 en la implementación de producción). */
fun interface IdGenerator {
    fun newId(): String
}
