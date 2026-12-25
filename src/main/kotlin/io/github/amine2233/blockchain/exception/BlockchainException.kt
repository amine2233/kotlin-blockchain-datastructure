package io.github.amine2233.blockchain.exception

sealed class BlockchainException(
    message: String,
) : Exception(message) {
    class InvalidGenesisBlock(
        message: String = "Genesis block is invalid",
    ) : BlockchainException(message)

    class InvalidBlockHash(
        index: Long,
    ) : BlockchainException("Block at index $index has an invalid hash")

    class InvalidPreviousHash(
        index: Long,
    ) : BlockchainException("Block at index $index does not reference the correct previous hash")

    class ProofOfWorkNotSatisfied(
        index: Long,
        difficulty: Int,
    ) : BlockchainException("Block at index $index does not satisfy difficulty $difficulty")

    class NoPendingTransactions : BlockchainException("There are no pending transactions to mine")
}
