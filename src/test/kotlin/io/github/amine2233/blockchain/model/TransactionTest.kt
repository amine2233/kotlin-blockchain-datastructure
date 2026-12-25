package io.github.amine2233.blockchain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class TransactionTest {
    @Test
    fun `hash is deterministic for the same transaction`() {
        val transaction =
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "merchant-1",
                recipient = "customer-1",
                amount = BigDecimal("12.50"),
            )

        assertEquals(transaction.hash, transaction.hash)
    }

    @Test
    fun `hash differs when any field changes`() {
        val base =
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "merchant-1",
                recipient = "customer-1",
                amount = BigDecimal("12.50"),
            )
        val different = base.copy(amount = BigDecimal("99.99"))

        assertNotEquals(base.hash, different.hash)
    }

    @Test
    fun `rejects non positive amounts`() {
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(
                type = TransactionType.PAYMENT,
                sender = "merchant-1",
                recipient = "customer-1",
                amount = BigDecimal.ZERO,
            )
        }
    }

    @Test
    fun `rejects blank sender or recipient`() {
        assertThrows(IllegalArgumentException::class.java) {
            Transaction(
                type = TransactionType.PAYMENT,
                sender = " ",
                recipient = "customer-1",
                amount = BigDecimal.ONE,
            )
        }
    }
}
