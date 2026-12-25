# kotlin-blockchain-datastructure

A minimal, dependency-free Kotlin implementation of a blockchain data structure, meant to be embedded as the ledger model inside a future POS (point-of-sale) application.

This repository is scoped to the **data structure only**: `Transaction`, `Block`, `Blockchain`, hashing and chain validation. It does not include networking, persistence, consensus across nodes, or a wallet/signing layer — those belong in the consuming application.

## Design

- `Transaction` — an immutable payment/refund/void record with a SHA-256 content hash.
- `Block` — an immutable, linked block containing a list of transactions, a proof-of-work `nonce` and its own SHA-256 `hash`. `Block.genesis()` builds the fixed first block; `Block.mine(...)` performs proof-of-work mining against a given difficulty.
- `Blockchain` — holds the chain of blocks and a pending-transaction pool. `addTransaction` queues a transaction, `minePendingTransactions` mines a new block from the pool, and `validate`/`isValid` walk the chain checking hashes, linkage and proof-of-work.

All model types live under `io.github.amine2233.blockchain.model`, hashing helpers under `io.github.amine2233.blockchain.crypto`, and chain-validation errors under `io.github.amine2233.blockchain.exception`.

## Requirements

Tooling versions are pinned in [`mise.toml`](./mise.toml) and resolved through [mise](https://mise.jdx.dev):

- Java (Temurin 21 LTS)
- Kotlin 2.5.0
- Gradle 9.9.4

## Getting started

```sh
mise trust
mise install
```

Then use the Gradle wrapper (pinned to Gradle 9.9.4) for all builds:

```sh
./gradlew build   # compile + test
./gradlew test    # run the test suite only
```

mise tasks are also available as shortcuts (`mise run build`, `mise run test`, `mise run check`, `mise run clean`).

## Usage

```kotlin
import io.github.amine2233.blockchain.model.Blockchain
import io.github.amine2233.blockchain.model.Transaction
import io.github.amine2233.blockchain.model.TransactionType
import java.math.BigDecimal

val ledger = Blockchain(difficulty = 4)

ledger.addTransaction(
    Transaction(
        type = TransactionType.PAYMENT,
        sender = "pos-terminal-1",
        recipient = "merchant-account",
        amount = BigDecimal("42.50"),
    ),
)

val minedBlock = ledger.minePendingTransactions()
check(ledger.isValid())
```

## Project layout

```
src/main/kotlin/io/github/amine2233/blockchain/
├── crypto/      # SHA-256 hashing helper
├── exception/   # Sealed BlockchainException hierarchy
└── model/       # Transaction, Block, Blockchain
src/test/kotlin/ # Mirrors the main source tree
```
