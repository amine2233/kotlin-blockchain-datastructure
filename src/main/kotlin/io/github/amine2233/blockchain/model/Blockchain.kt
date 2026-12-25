package io.github.amine2233.blockchain.model

import io.github.amine2233.blockchain.exception.BlockchainException
import kotlinx.serialization.Serializable
import java.time.Instant

class Blockchain private constructor(
    val difficulty: Int,
    private val mutableChain: MutableList<Block>,
) : Collection<Block> by mutableChain {
    constructor(difficulty: Int = 4) : this(difficulty, mutableListOf(Block.genesis()))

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

        val minedBlock =
            Block.mine(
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

    /**
     * A JSON-serializable, immutable view of the chain, suitable for a Ktor response
     * body or for persisting/restoring state across process restarts.
     */
    fun toSnapshot(): BlockchainSnapshot = BlockchainSnapshot(difficulty, chain)

    companion object {
        /** Rebuilds a [Blockchain] from a previously captured [BlockchainSnapshot]. */
        fun fromSnapshot(snapshot: BlockchainSnapshot): Blockchain {
            require(snapshot.chain.isNotEmpty()) { "Snapshot must contain at least the genesis block" }

            val blockchain = Blockchain(snapshot.difficulty, snapshot.chain.toMutableList())
            blockchain.validate()
            return blockchain
        }
    }
}

@Serializable
data class BlockchainSnapshot(
    val difficulty: Int,
    val chain: List<Block>,
)
