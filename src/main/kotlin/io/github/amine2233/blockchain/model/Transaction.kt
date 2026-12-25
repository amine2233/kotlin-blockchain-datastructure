package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.crypto.HashUtils
import io.github.amine2233.blockchain.serialization.BigDecimalSerializer
import io.github.amine2233.blockchain.serialization.InstantIsoSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Serializable
enum class TransactionType {
    PAYMENT,
    REFUND,
    VOID,
}

@Serializable
data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val type: TransactionType,
    val sender: String,
    val recipient: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    @Serializable(with = InstantIsoSerializer::class)
    val timestamp: Instant = Instant.now(),
) {
    init {
        require(amount > BigDecimal.ZERO) { "Transaction amount must be positive" }
        require(sender.isNotBlank()) { "Transaction sender must not be blank" }
        require(recipient.isNotBlank()) { "Transaction recipient must not be blank" }
    }

    val hash: String
        get() = HashUtils.sha256("$id$type$sender$recipient$amount$timestamp")
}
