package com.poliwallet.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.poliwallet.data.local.PoliWalletDatabase
import com.poliwallet.data.local.seed.DefaultCatalog
import com.poliwallet.data.local.seed.SeedDatabaseCallback
import com.poliwallet.data.sync.OutboxOperationFactory
import com.poliwallet.domain.common.IdGenerator
import com.poliwallet.domain.model.Currency
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.Transaction
import com.poliwallet.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

/**
 * Prueba instrumentada de la capa Room + Outbox (Reglas 3, 4 y 8).
 */
@RunWith(AndroidJUnit4::class)
class OfflineFirstTransactionRepositoryTest {

    private val fixedInstant = Instant.parse("2026-12-04T18:00:00Z")
    private val fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC)

    private lateinit var database: PoliWalletDatabase
    private lateinit var repository: OfflineFirstTransactionRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, PoliWalletDatabase::class.java)
            .addCallback(SeedDatabaseCallback(fixedClock))
            .allowMainThreadQueries()
            .build()

        repository = OfflineFirstTransactionRepository(
            database = database,
            transactionDao = database.transactionDao(),
            syncOperationDao = database.syncOperationDao(),
            outboxFactory = OutboxOperationFactory(
                idGenerator = IdGenerator { UUID.randomUUID().toString() },
                clock = fixedClock,
            ),
            clock = fixedClock,
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun semillaPrecargaSieteCategoriasYCuatroMetodosDePago() = runTest {
        // Abre la BD para disparar onCreate
        val categories = database.categoryDao().observeActive(null).first()
        val methods = database.paymentMethodDao().observeActive().first()

        assertEquals(7, categories.size)
        assertEquals(4, methods.size)
        assertTrue(categories.any { it.systemKey == DefaultCatalog.KEY_FOOD })
        assertTrue(categories.any { it.systemKey == DefaultCatalog.KEY_INCOME })
        assertTrue(methods.any { it.systemKey == DefaultCatalog.KEY_CASH })
    }

    @Test
    fun guardarMovimientoInsertaTransaccionYOperacionOutboxPending() = runTest {
        val foodCategoryId = DefaultCatalog.categories.first { it.systemKey == DefaultCatalog.KEY_FOOD }.id
        val txId = UUID.randomUUID().toString()
        val tx = Transaction(
            id = txId,
            userId = null,
            type = TransactionType.EXPENSE,
            amountMinor = 8500L,
            currency = Currency.MXN,
            categoryId = foodCategoryId,
            paymentMethodId = DefaultCatalog.paymentMethods.first().id,
            universityPlaceId = null,
            occurredAt = fixedInstant,
            description = "Desayuno",
            version = 1,
            createdAt = fixedInstant,
            updatedAt = fixedInstant,
            deletedAt = null,
            syncStatus = SyncStatus.PENDING,
        )

        repository.save(tx)

        val details = repository.observeTransactionDetails().first()
        val outbox = database.syncOperationDao().getAll()

        assertEquals(1, details.size)
        assertEquals(txId, details.single().transaction.id)
        assertEquals(8500L, details.single().transaction.amountMinor)
        assertEquals(1, outbox.size)
        assertEquals(SyncEntityType.TRANSACTION, outbox.single().entityType)
        assertEquals(txId, outbox.single().entityId)
        assertEquals(SyncOperationType.CREATE, outbox.single().operationType)
        assertEquals(SyncStatus.PENDING, outbox.single().status)
        assertEquals(0, outbox.single().attempts)
    }

    @Test
    fun errorDeIntegridadRevierteTransaccionYNoDejaFilaEnOutbox() = runTest {
        val invalidTx = Transaction(
            id = UUID.randomUUID().toString(),
            userId = null,
            type = TransactionType.EXPENSE,
            amountMinor = 5000L,
            currency = Currency.MXN,
            categoryId = "categoria-inexistente",
            paymentMethodId = null,
            universityPlaceId = null,
            occurredAt = fixedInstant,
            description = null,
            version = 1,
            createdAt = fixedInstant,
            updatedAt = fixedInstant,
            deletedAt = null,
            syncStatus = SyncStatus.PENDING,
        )

        var threwConstraint = false
        try {
            repository.save(invalidTx)
        } catch (_: SQLiteConstraintException) {
            threwConstraint = true
        }

        assertTrue("Se esperaba SQLiteConstraintException por FK inválida", threwConstraint)
        assertEquals(0, database.transactionDao().countActive())
        assertTrue(database.syncOperationDao().getAll().isEmpty())
    }
}
