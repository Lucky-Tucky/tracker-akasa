package com.taskflow.security

import com.taskflow.model.CustomUserDetail
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.Date
import javax.crypto.SecretKey

@Component
class AuthUtils(
    @Value("\${spring.jwt.key}")
    private val jwtKey: String,
) {

    private fun getSigningKey(): SecretKey {
        val keyBytes = Decoders.BASE64.decode(jwtKey)
        return Keys.hmacShaKeyFor(keyBytes)
    }

    fun generateJwtToken(user: CustomUserDetail, expiryTime: Long): String {
        val now = Date()
        val expiry = Date(now.time + expiryTime * 60_000L)
        return Jwts.builder()
            .subject(user.userId)
            .claim("userId", user.userId)
            .claim("email", user.username) // username here is the userId string; keep claim minimal
            .issuedAt(now)
            .expiration(expiry)
            .signWith(getSigningKey())
            .compact()
    }

    fun getJwtClaim(token: String): String {
        val claims: Claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .payload

        val userId = claims["userId"] as? String
        if (!userId.isNullOrBlank()) return userId
        return claims.subject.orEmpty()
    }

    fun hashToken(token: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(token.toByteArray(StandardCharsets.UTF_8))
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: NoSuchAlgorithmException) {
            throw RuntimeException("Error hashing token", e)
        }
    }
}
