# kotlin-blockchain-datastructure

A minimal, dependency-free Kotlin implementation of a blockchain data structure, meant to be embedded as the ledger model inside a future POS (point-of-sale) application.

This repository is scoped to the **data structure only**: `Transaction`, `Block`, `Blockchain`, hashing and chain validation. It does not include networking, consensus across nodes, or a wallet/signing layer — those belong in the consuming application. It is however safe to depend on directly from a backend service (e.g. a [Ktor](https://ktor.io) server module): see [Backend / Ktor compatibility](#backend--ktor-compatibility).

## Design

- `Transaction` — an immutable payment/refund/void record with a SHA-256 content hash.
- `Block` — an immutable, linked block containing a list of transactions, a proof-of-work `nonce` and its own SHA-256 `hash`. `Block.genesis()` builds the fixed first block; `Block.mine(...)` performs proof-of-work mining against a given difficulty.
- `Blockchain` — holds the chain of blocks and a pending-transaction pool. `addTransaction` queues a transaction, `minePendingTransactions` mines a new block from the pool, and `validate`/`isValid` walk the chain checking hashes, linkage and proof-of-work. `Blockchain` implements the read-only Kotlin `Collection<Block>` protocol (by delegation), so it can be iterated, counted, filtered, etc. directly: `for (block in blockchain) { ... }`.

All model types live under `io.github.amine2233.blockchain.model`, hashing helpers under `io.github.amine2233.blockchain.crypto`, chain-validation errors under `io.github.amine2233.blockchain.exception`, and `kotlinx.serialization` adapters under `io.github.amine2233.blockchain.serialization`.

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

mise tasks are also available as shortcuts (`mise run build`, `mise run test`, `mise run lint`, `mise run clean`).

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

// Blockchain implements Collection<Block>, so it iterates directly:
for (block in ledger) {
    println("#${block.index} -> ${block.hash}")
}
println("block count: ${ledger.size}")
```

## Backend / Ktor compatibility

- `Transaction` and `Block` are annotated `@Serializable` (kotlinx.serialization), with custom adapters for `java.time.Instant` (ISO-8601 string) and `java.math.BigDecimal` (plain string, to avoid JSON-number precision loss on monetary amounts). They serialize as plain JSON out of the box.
- `Blockchain` itself is a mutable, stateful class and is intentionally **not** `@Serializable`. Use `blockchain.toSnapshot()` to get an immutable, serializable `BlockchainSnapshot(difficulty, chain)`, and `Blockchain.fromSnapshot(snapshot)` to restore (and re-validate) a `Blockchain` from one — e.g. when loading persisted state at startup or returning/accepting chain state over HTTP.
- The `kotlinx-serialization-json` dependency is declared as a Gradle `api(...)` dependency, so a Ktor module depending on this project automatically gets the serializer runtime needed by `ContentNegotiation { json() }`.

```kotlin
// Ktor server module (separate module/project), example usage:
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.github.amine2233.blockchain.model.Blockchain

fun main() {
    val ledger = Blockchain(difficulty = 4)

    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) { json() }
        routing {
            get("/chain") { call.respond(ledger.toSnapshot()) }
            post("/transactions") {
                ledger.addTransaction(call.receive())
                call.respond(HttpStatusCode.Accepted)
            }
        }
    }.start(wait = true)
}
```

## CI/CD

CI and releases come from [kotlin-ci-shared](https://github.com/amine2233/kotlin-ci-shared).
All logic lives in `mise.toml`:

- `mise run test` / `mise run lint` — what the `CI` workflow runs on pull requests.
- **Actions → Release → Run workflow** runs semantic-release (or automatically
  on every push to `main` when the repo variable `AUTO_RELEASE=true` is set): it tags
  `vX.Y.Z`, updates `CHANGELOG.md`, publishes `io.github.amine2233:kotlin-blockchain-datastructure` to GitHub
  Packages and creates the GitHub release with the jars attached.
- `mise run release --dry-run` previews the next version locally.

## Project layout

```
src/main/kotlin/io/github/amine2233/blockchain/
├── crypto/         # SHA-256 hashing helper
├── exception/      # Sealed BlockchainException hierarchy
├── model/          # Transaction, Block, Blockchain, BlockchainSnapshot
└── serialization/  # kotlinx.serialization adapters (Instant, BigDecimal)
src/test/kotlin/    # Mirrors the main source tree
```
