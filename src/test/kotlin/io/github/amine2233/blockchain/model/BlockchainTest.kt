package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.exception.BlockchainException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class BlockchainTest {

    @Test
    fun `new blockchain starts with only the genesis block`() {
        val blockchain = Blockchain(difficulty = 1)

        assertEquals(1, blockchain.chain.size)
        assertTrue(blockchain.isValid())
    }

    @Test
    fun `mining pending transactions appends a valid block`() {
        val blockchain = Blockchain(difficulty = 2)
        blockchain.addTransaction(
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "merchant-1",
                recipient = "customer-1",
                amount = BigDecimal("25.00"),
            ),
        )

        val minedBlock = blockchain.minePendingTransactions()

        assertEquals(2, blockchain.chain.size)
        assertEquals(minedBlock, blockchain.latestBlock)
        assertTrue(blockchain.pendingTransactions.isEmpty())
        assertTrue(blockchain.isValid())
    }

    @Test
    fun `mining without pending transactions throws`() {
        val blockchain = Blockchain(difficulty = 1)

        assertThrows(BlockchainException.NoPendingTransactions::class.java) {
            blockchain.minePendingTransactions()
        }
    }

    @Test
    fun `tampering with a mined block invalidates the chain`() {
        val blockchain = Blockchain(difficulty = 1)
        blockchain.addTransaction(
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "merchant-1",
                recipient = "customer-1",
                amount = BigDecimal("25.00"),
            ),
        )
        blockchain.minePendingTransactions()

        val chainField = Blockchain::class.java.getDeclaredField("mutableChain")
        chainField.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val chain = chainField.get(blockchain) as MutableList<Block>
        chain[1] = chain[1].copy(nonce = chain[1].nonce + 1)

        assertThrows(BlockchainException.InvalidBlockHash::class.java) {
            blockchain.validate()
        }
    }
}
