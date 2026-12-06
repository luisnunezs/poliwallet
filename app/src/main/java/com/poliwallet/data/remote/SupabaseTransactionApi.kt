package com.poliwallet.data.remote

import com.poliwallet.data.local.entity.FinancialTransactionEntity
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseTransactionApi @Inject constructor() {

    fun upsert(entity: FinancialTransactionEntity) {
        val body = JSONObject().apply {
            put("id", entity.id)
            put("type", entity.type.name)
            put("amount_minor", entity.amountMinor)
            put("currency", entity.currency)
            put("category_id", entity.categoryId)
            put("payment_method_id", entity.paymentMethodId ?: JSONObject.NULL)
            put("occurred_at", entity.occurredAt.toString())
            put("description", entity.description ?: JSONObject.NULL)
            put("created_at", entity.createdAt.toString())
            put("updated_at", entity.updatedAt.toString())
            put("deleted_at", entity.deletedAt?.toString() ?: JSONObject.NULL)
        }
        val url = URI("${SupabaseConfig.BASE_URL}/rest/v1/financial_transactions").toURL()
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.ANON_KEY)
            connection.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.ANON_KEY}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }
                throw IOException("HTTP $code: $error")
            }
        } finally {
            connection.disconnect()
        }
    }
}