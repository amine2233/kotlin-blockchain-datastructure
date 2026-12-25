package io.github.amine2233.blockchain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant

class BlockTest {
    @Test
    fun `genesis block has a stable well-known hash`() {
        val genesis = Block.genesis()

        assertEquals(0L, genesis.index)
        assertEquals(Block.GENESIS_PREVIOUS_HASH, genesis.previousHash)
        assertTrue(genesis.isHashValid())
    }

    @Test
    fun `mined block satisfies the requested difficulty`() {
        val transactions =
            listOf(
                Transaction(
                    type = TransactionType.PAYMENT,
                    sender = "merchant-1",
                    recipient = "customer-1",
                    amount = BigDecimal("10.00"),
                ),
            )

        val block =
            Block.mine(
                index = 1,
                timestamp = Instant.now(),
                transactions = transactions,
                previousHash = Block.genesis().hash,
                difficulty = 2,
            )

        assertTrue(block.meetsDifficulty(2))
        assertTrue(block.isHashValid())
    }

    @Test
    fun `tampering with a block invalidates its hash`() {
        val block =
            Block.mine(
                index = 1,
                timestamp = Instant.now(),
                transactions = emptyList(),
                previousHash = Block.genesis().hash,
                difficulty = 1,
            )

        val tampered = block.copy(nonce = block.nonce + 1)

        assertTrue(!tampered.isHashValid())
    }
}
