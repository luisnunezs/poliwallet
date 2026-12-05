package com.poliwallet.domain.model

import java.time.Instant
import java.time.LocalDate

/** Tipo de periodo de un presupuesto. El semanal es el predeterminado (SRS). */
enum class BudgetPeriodType { WEEKLY, MONTHLY, CUSTOM }

/**
 * Límite de gasto general ([categoryId] = `null`) o por categoría.
 *
 * @property amountMinor límite en centavos.
 * @property startDate inicio de vigencia; para CUSTOM define el inicio del periodo.
 * @property endDate fin de vigencia (obligatorio para CUSTOM); `null` = sin fecha de fin.
 */
data class Budget(
    val id: String,
    val userId: String?,
    val categoryId: String?,
    val amountMinor: Long,
    val periodType: BudgetPeriodType,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val version: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)
