package com.taskflow.security

import com.taskflow.model.CustomUserDetail
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import org.springframework.beans.factory.annotation.Value
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import javax.crypto.SecretKey
import java.util.Date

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
        return Jwts.builder()
            .subject(user.username)
            .claim("userId", user.username)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiryTime * 60 * 1000))
            .signWith(getSigningKey())
            .compact()
    }

    fun getJwtClaim(token: String): String {
        val claims: Claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .payload

        return claims.subject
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