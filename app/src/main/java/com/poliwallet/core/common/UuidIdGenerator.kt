package com.poliwallet.core.common

import com.poliwallet.domain.common.IdGenerator
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Genera UUID v4 en el dispositivo (Regla 2, DD-03). */
@Singleton
class UuidIdGenerator @Inject constructor() : IdGenerator {
    override fun newId(): String = UUID.randomUUID().toString()
}
