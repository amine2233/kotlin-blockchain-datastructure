package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.crypto.HashUtils
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class TransactionType {
    PAYMENT,
    REFUND,
    VOID,
}

data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val type: TransactionType,
    val sender: String,
    val recipient: String,
    val amount: BigDecimal,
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
