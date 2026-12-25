package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.exception.BlockchainException
import java.time.Instant

class Blockchain(val difficulty: Int = 4) {

    private val mutableChain: MutableList<Block> = mutableListOf(Block.genesis())
    private val mutablePendingTransactions: MutableList<Transaction> = mutableListOf()

    val chain: List<Block>
        get() = mutableChain.toList()

    val pendingTransactions: List<Transaction>
        get() = mutablePendingTransactions.toList()

    val latestBlock: Block
        get() = mutableChain.last()

    fun addTransaction(transaction: Transaction) {
        mutablePendingTransactions += transaction
    }

    fun minePendingTransactions(): Block {
        if (mutablePendingTransactions.isEmpty()) {
            throw BlockchainException.NoPendingTransactions()
        }

        val minedBlock = Block.mine(
            index = latestBlock.index + 1,
            timestamp = Instant.now(),
            transactions = mutablePendingTransactions.toList(),
            previousHash = latestBlock.hash,
            difficulty = difficulty,
        )

        mutableChain += minedBlock
        mutablePendingTransactions.clear()
        return minedBlock
    }

    fun isValid(): Boolean = runCatching { validate() }.isSuccess

    fun validate() {
        val genesis = mutableChain.first()
        if (genesis != Block.genesis()) {
            throw BlockchainException.InvalidGenesisBlock()
        }

        for (i in 1 until mutableChain.size) {
            val current = mutableChain[i]
            val previous = mutableChain[i - 1]

            if (!current.isHashValid()) {
                throw BlockchainException.InvalidBlockHash(current.index)
            }
            if (current.previousHash != previous.hash) {
                throw BlockchainException.InvalidPreviousHash(current.index)
            }
            if (!current.meetsDifficulty(difficulty)) {
                throw BlockchainException.ProofOfWorkNotSatisfied(current.index, difficulty)
            }
        }
    }
}
