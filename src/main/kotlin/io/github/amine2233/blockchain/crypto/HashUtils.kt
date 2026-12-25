package io.github.amine2233.blockchain.crypto

import java.security.MessageDigest

object HashUtils {

    private const val SHA_256 = "SHA-256"

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance(SHA_256).digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
