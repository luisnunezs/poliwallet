package com.poliwallet.data.local.seed

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.Clock

/**
 * Precarga categorías comunes y métodos de pago en la creación inicial de la base de datos.
 * Se ejecuta dentro de `onCreate`, por lo que los catálogos ya existen antes de cualquier consulta.
 */
class SeedDatabaseCallback(
    private val clock: Clock,
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val nowMillis = clock.millis()

        db.beginTransaction()
        try {
            for (category in DefaultCatalog.categories) {
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO categories
                    (id, owner_id, name, system_key, type, icon, is_active, created_at, updated_at)
                    VALUES (?, NULL, ?, ?, ?, ?, 1, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(
                        category.id,
                        category.defaultName,
                        category.systemKey,
                        category.type.name,
                        category.icon,
                        nowMillis,
                        nowMillis,
                    ),
                )
            }

            for (method in DefaultCatalog.paymentMethods) {
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO payment_methods
                    (id, user_id, name, system_key, method_type, is_active, created_at, updated_at)
                    VALUES (?, NULL, ?, ?, ?, 1, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(
                        method.id,
                        method.defaultName,
                        method.systemKey,
                        method.methodType.name,
                        nowMillis,
                        nowMillis,
                    ),
                )
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
