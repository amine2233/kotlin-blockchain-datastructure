package io.github.amine2233.blockchain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class BlockchainCollectionTest {
    @Test
    fun `blockchain is iterable over its blocks in order`() {
        val blockchain = Blockchain(difficulty = 1)
        blockchain.addTransaction(
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "pos-terminal-1",
                recipient = "merchant-account",
                amount = BigDecimal("5.00"),
            ),
        )
        blockchain.minePendingTransactions()

        val indices = mutableListOf<Long>()
        for (block in blockchain) {
            indices += block.index
        }

        assertEquals(listOf(0L, 1L), indices)
    }

    @Test
    fun `blockchain exposes standard Collection operations`() {
        val blockchain = Blockchain(difficulty = 1)

        assertEquals(1, blockchain.size)
        assertFalse(blockchain.isEmpty())
        assertTrue(blockchain.contains(Block.genesis()))
        assertEquals(listOf(Block.genesis()), blockchain.toList())
        assertEquals(1, blockchain.count { it.index == 0L })
    }
}
