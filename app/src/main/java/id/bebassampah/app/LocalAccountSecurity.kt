package id.bebassampah.app

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object LocalAccountSecurity {
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    suspend fun createAccount(emailInput: String, password: String): LocalAccount = withContext(Dispatchers.Default) {
        val email = normalizeEmail(emailInput)
        val salt = randomBytes(SALT_BYTES)
        LocalAccount(
            id = UUID.randomUUID().toString(),
            email = email,
            salt = encode(salt),
            passwordHash = encode(deriveKey(password, salt)),
            createdAt = System.currentTimeMillis(),
        )
    }

    suspend fun verifyPassword(account: LocalAccount, password: String): Boolean = withContext(Dispatchers.Default) {
        runCatching {
            MessageDigest.isEqual(decode(account.passwordHash), deriveKey(password, decode(account.salt)))
        }.getOrDefault(false)
    }

    suspend fun createBackup(
        account: LocalAccount,
        entries: List<WasteEntry>,
        pickups: List<Pickup>,
        profile: Map<String, String>,
        password: String,
    ): ByteArray = withContext(Dispatchers.Default) {
        require(MessageDigest.isEqual(decode(account.passwordHash), deriveKey(password, decode(account.salt)))) {
            "Kata sandi akun lokal tidak cocok."
        }
        val payload = JSONObject()
            .put("version", 1)
            .put("account", JSONObject()
                .put("id", account.id)
                .put("email", account.email)
                .put("salt", account.salt)
                .put("passwordHash", account.passwordHash)
                .put("createdAt", account.createdAt))
            .put("entries", JSONArray().apply {
                entries.forEach { put(JSONObject().put("category", it.category).put("weight", it.weight).put("location", it.location)) }
            })
            .put("pickups", JSONArray().apply {
                pickups.forEach { put(JSONObject().put("place", it.place).put("address", it.address).put("date", it.date).put("time", it.time).put("waste", it.waste).put("status", it.status)) }
            })
            .put("profile", JSONObject().apply { profile.forEach { (key, value) -> put(key, value) } })
            .toString().toByteArray(Charsets.UTF_8)

        val encryptionSalt = randomBytes(SALT_BYTES)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(deriveKey(password, encryptionSalt), "AES"))
        val ciphertext = cipher.doFinal(payload)
        JSONObject()
            .put("version", 1)
            .put("salt", encode(encryptionSalt))
            .put("iv", encode(cipher.iv))
            .put("data", encode(ciphertext))
            .toString().toByteArray(Charsets.UTF_8)
    }

    suspend fun openBackup(bytes: ByteArray, emailInput: String, password: String): BackupRestoreResult = withContext(Dispatchers.Default) {
        try {
            val envelope = JSONObject(String(bytes, Charsets.UTF_8))
            require(envelope.getInt("version") == 1) { "Format backup belum didukung." }
            val salt = decode(envelope.getString("salt"))
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(deriveKey(password, salt), "AES"), GCMParameterSpec(128, decode(envelope.getString("iv"))))
            val payload = JSONObject(String(cipher.doFinal(decode(envelope.getString("data"))), Charsets.UTF_8))
            require(payload.getInt("version") == 1) { "Versi isi backup belum didukung." }

            val accountJson = payload.getJSONObject("account")
            val account = LocalAccount(
                id = accountJson.getString("id"),
                email = normalizeEmail(accountJson.getString("email")),
                salt = accountJson.getString("salt"),
                passwordHash = accountJson.getString("passwordHash"),
                createdAt = accountJson.getLong("createdAt"),
            )
            require(account.email == normalizeEmail(emailInput)) { "Email tidak cocok dengan file backup." }
            require(MessageDigest.isEqual(decode(account.passwordHash), deriveKey(password, decode(account.salt)))) {
                "Kata sandi tidak cocok dengan file backup."
            }

            val entries = payload.getJSONArray("entries").toWasteEntries(account.id)
            val pickups = payload.getJSONArray("pickups").toPickups(account.id)
            val profileJson = payload.getJSONObject("profile")
            val profile = buildMap { profileJson.keys().forEach { key -> put(key, profileJson.getString(key)) } }
            BackupRestoreResult(account, profile, entries, pickups)
        } catch (error: Exception) {
            if (error.message?.startsWith("Email ") == true || error.message?.startsWith("Kata sandi ") == true || error.message?.startsWith("Format ") == true || error.message?.startsWith("Versi ") == true) throw error
            throw IllegalArgumentException("Backup tidak bisa dibuka. Periksa file dan kata sandinya.")
        }
    }

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    private fun JSONArray.toWasteEntries(ownerId: String) = List(length()) { index ->
        getJSONObject(index).let { WasteEntry(it.getString("category"), it.getString("weight"), it.getString("location"), ownerId) }
    }

    private fun JSONArray.toPickups(ownerId: String) = List(length()) { index ->
        getJSONObject(index).let { Pickup(it.getString("place"), it.getString("address"), it.getString("date"), it.getString("time"), it.getString("waste"), it.getString("status"), ownerId) }
    }

    private fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val passwordChars = password.toCharArray()
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }

    private fun randomBytes(size: Int): ByteArray = ByteArray(size).also(SecureRandom()::nextBytes)
    private fun encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(value: String): ByteArray = Base64.decode(value, Base64.NO_WRAP)
}
