package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.exception.BlockchainException
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class BlockchainSerializationTest {
    private val json = Json { prettyPrint = false }

    @Test
    fun `blockchain snapshot round-trips through JSON`() {
        val blockchain = Blockchain(difficulty = 1)
        blockchain.addTransaction(
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "pos-terminal-1",
                recipient = "merchant-account",
                amount = BigDecimal("42.50"),
            ),
        )
        blockchain.minePendingTransactions()

        val encoded = json.encodeToString(BlockchainSnapshot.serializer(), blockchain.toSnapshot())
        val decoded = json.decodeFromString(BlockchainSnapshot.serializer(), encoded)
        val restored = Blockchain.fromSnapshot(decoded)

        assertEquals(blockchain.difficulty, restored.difficulty)
        assertEquals(blockchain.chain, restored.chain)
        assertTrue(restored.isValid())
    }

    @Test
    fun `tampered snapshot fails to restore`() {
        val blockchain = Blockchain(difficulty = 1)
        blockchain.addTransaction(
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "pos-terminal-1",
                recipient = "merchant-account",
                amount = BigDecimal("10.00"),
            ),
        )
        blockchain.minePendingTransactions()

        val tamperedChain = blockchain.chain.toMutableList()
        tamperedChain[1] = tamperedChain[1].copy(nonce = tamperedChain[1].nonce + 1)
        val tamperedSnapshot = BlockchainSnapshot(blockchain.difficulty, tamperedChain)

        assertThrows(BlockchainException.InvalidBlockHash::class.java) {
            Blockchain.fromSnapshot(tamperedSnapshot)
        }
    }
}
