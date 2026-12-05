package com.poliwallet.domain.repository

/**
 * CONTRATO FUTURO (fase IA: Edge Function → Groq). Sin implementación en la fase 0/1.
 *
 * Reglas del SDD (DD-06, D-09):
 * - Requiere conexión y consentimiento explícito; la API key nunca va en el APK.
 * - Solo se envían totales agregados y categorías resumidas. Se excluyen email, nombre,
 *   identificadores, descripciones libres, tickets, tokens y transacciones completas.
 * - Sin conexión o sin consentimiento, se usan las recomendaciones locales por reglas.
 */
interface AssistantRepository {
    suspend fun ask(question: String, summary: AggregatedFinancialSummary): AssistantAnswer
}

/** Resumen mínimo y agregado que se puede compartir con el asistente. Importes en centavos. */
data class AggregatedFinancialSummary(
    val periodLabel: String,
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val expenseByCategoryKey: Map<String, Long>,
    val budgetLimitMinor: Long?,
)

sealed interface AssistantAnswer {
    data class Text(val content: String) : AssistantAnswer
    data object ConsentRequired : AssistantAnswer
    data object Offline : AssistantAnswer
    data class Failure(val reason: String) : AssistantAnswer
}
