package com.poliwallet.data.local.converter

import androidx.room.TypeConverter
import com.poliwallet.domain.model.BudgetPeriodType
import com.poliwallet.domain.model.CategoryType
import com.poliwallet.domain.model.PaymentMethodType
import com.poliwallet.domain.model.SyncEntityType
import com.poliwallet.domain.model.SyncOperationType
import com.poliwallet.domain.model.SyncStatus
import com.poliwallet.domain.model.TransactionType
import java.time.Instant
import java.time.LocalDate

class Converters {

    @TypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun localDateToEpochDay(value: LocalDate?): Long? = value?.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun transactionTypeToString(value: TransactionType): String = value.name

    @TypeConverter
    fun stringToTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun categoryTypeToString(value: CategoryType): String = value.name

    @TypeConverter
    fun stringToCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun paymentMethodTypeToString(value: PaymentMethodType): String = value.name

    @TypeConverter
    fun stringToPaymentMethodType(value: String): PaymentMethodType = PaymentMethodType.valueOf(value)

    @TypeConverter
    fun budgetPeriodTypeToString(value: BudgetPeriodType): String = value.name

    @TypeConverter
    fun stringToBudgetPeriodType(value: String): BudgetPeriodType = BudgetPeriodType.valueOf(value)

    @TypeConverter
    fun syncStatusToString(value: SyncStatus): String = value.name

    @TypeConverter
    fun stringToSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)

    @TypeConverter
    fun syncEntityTypeToString(value: SyncEntityType): String = value.name

    @TypeConverter
    fun stringToSyncEntityType(value: String): SyncEntityType = SyncEntityType.valueOf(value)

    @TypeConverter
    fun syncOperationTypeToString(value: SyncOperationType): String = value.name

    @TypeConverter
    fun stringToSyncOperationType(value: String): SyncOperationType = SyncOperationType.valueOf(value)
}
