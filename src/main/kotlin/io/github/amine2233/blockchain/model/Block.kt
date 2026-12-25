package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.crypto.HashUtils
import io.github.amine2233.blockchain.serialization.InstantIsoSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class Block(
    val index: Long,
    @Serializable(with = InstantIsoSerializer::class)
    val timestamp: Instant,
    val transactions: List<Transaction>,
    val previousHash: String,
    val nonce: Long,
    val hash: String,
) {
    fun isHashValid(): Boolean = hash == computeHash(index, timestamp, transactions, previousHash, nonce)

    fun meetsDifficulty(difficulty: Int): Boolean = hash.hasLeadingZeros(difficulty)

    companion object {
        const val GENESIS_PREVIOUS_HASH = "0"

        fun genesis(): Block {
            val index = 0L
            val timestamp = Instant.EPOCH
            val transactions = emptyList<Transaction>()
            val previousHash = GENESIS_PREVIOUS_HASH
            val nonce = 0L
            val hash = computeHash(index, timestamp, transactions, previousHash, nonce)
            return Block(index, timestamp, transactions, previousHash, nonce, hash)
        }

        fun mine(
            index: Long,
            timestamp: Instant,
            transactions: List<Transaction>,
            previousHash: String,
            difficulty: Int,
        ): Block {
            require(difficulty >= 0) { "Difficulty must not be negative" }

            var nonce = 0L
            var hash = computeHash(index, timestamp, transactions, previousHash, nonce)
            while (!hash.hasLeadingZeros(difficulty)) {
                nonce++
                hash = computeHash(index, timestamp, transactions, previousHash, nonce)
            }
            return Block(index, timestamp, transactions, previousHash, nonce, hash)
        }

        private fun computeHash(
            index: Long,
            timestamp: Instant,
            transactions: List<Transaction>,
            previousHash: String,
            nonce: Long,
        ): String {
            val transactionsDigest = transactions.joinToString(separator = "") { it.hash }
            return HashUtils.sha256("$index$timestamp$transactionsDigest$previousHash$nonce")
        }

        private fun String.hasLeadingZeros(count: Int): Boolean = startsWith("0".repeat(count))
    }
}
