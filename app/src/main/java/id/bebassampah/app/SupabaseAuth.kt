package id.bebassampah.app

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val email: String,
    val userId: String,
    val expiresAtEpochSeconds: Long,
)

sealed interface AuthOutcome {
    data class SignedIn(val session: AuthSession) : AuthOutcome
    data object EmailConfirmationRequired : AuthOutcome
    data class Failed(val message: String) : AuthOutcome
}

class SupabaseAuth {
    private companion object {
        const val RECOVERY_REDIRECT = "ecocycle://auth/reset"
    }

    private val projectUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    suspend fun signIn(email: String, password: String): AuthOutcome = authenticate(
        path = "/auth/v1/token?grant_type=password",
        body = JSONObject().put("email", email).put("password", password),
    )

    suspend fun signUp(email: String, password: String): AuthOutcome = authenticate(
        path = "/auth/v1/signup",
        body = JSONObject().put("email", email).put("password", password),
    )

    suspend fun refresh(refreshToken: String): AuthSession? = runCatching {
        sessionFrom(request("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken)))
    }.getOrNull()

    suspend fun sendPasswordReset(email: String) {
        request("/auth/v1/recover?redirect_to=${Uri.encode(RECOVERY_REDIRECT)}", JSONObject().put("email", email))
    }

    fun recoveryToken(uri: Uri): String? {
        val fragmentParams = uri.fragment?.let { Uri.parse("https://local.invalid/?$it") }
        val type = uri.getQueryParameter("type") ?: fragmentParams?.getQueryParameter("type")
        if (type != "recovery") return null
        return uri.getQueryParameter("access_token") ?: fragmentParams?.getQueryParameter("access_token")
    }

    suspend fun updatePassword(accessToken: String, newPassword: String) {
        request("/auth/v1/user", JSONObject().put("password", newPassword), accessToken, method = "PUT")
    }

    suspend fun signOut(session: AuthSession) {
        signOut(session.accessToken)
    }

    suspend fun signOut(accessToken: String) {
        request("/auth/v1/logout", JSONObject(), accessToken)
    }

    private suspend fun authenticate(path: String, body: JSONObject): AuthOutcome {
        return try {
            val response = request(path, body)
            if (response.has("access_token")) {
                AuthOutcome.SignedIn(sessionFrom(response))
            } else {
                AuthOutcome.EmailConfirmationRequired
            }
        } catch (error: Exception) {
            AuthOutcome.Failed(error.message ?: "Login gagal. Coba lagi.")
        }
    }

    private fun sessionFrom(json: JSONObject): AuthSession {
        val user = json.optJSONObject("user") ?: error("Data akun dari server tidak lengkap.")
        val accessToken = json.optString("access_token")
        val refreshToken = json.optString("refresh_token")
        if (accessToken.isBlank() || refreshToken.isBlank()) error("Server belum memberi sesi login.")
        val email = user.optString("email")
        val userId = user.optString("id")
        if (userId.isBlank()) error("Server belum memberi identitas akun.")
        val expiresIn = json.optLong("expires_in", 3600)
        return AuthSession(accessToken, refreshToken, email, userId, System.currentTimeMillis() / 1000 + expiresIn)
    }

    private suspend fun request(path: String, body: JSONObject, bearerToken: String? = null, method: String = "POST"): JSONObject = withContext(Dispatchers.IO) {
        check(projectUrl.startsWith("https://") && publishableKey.isNotBlank()) {
            "Login online belum disiapkan. Isi SUPABASE_URL dan SUPABASE_PUBLISHABLE_KEY di local.properties."
        }
        val connection = (URL("$projectUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("apikey", publishableKey)
            bearerToken?.let { setRequestProperty("Authorization", "Bearer $it") }
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = if (text.isBlank()) JSONObject() else JSONObject(text)
            if (status !in 200..299) {
                val message = json.optString("msg").ifBlank {
                    json.optString("message").ifBlank { json.optString("error_description") }
                }
                throw IllegalStateException(message.ifBlank { "Server login memberi respons $status." })
            }
            json
        } finally {
            connection.disconnect()
        }
    }
}

class SecureSessionStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("eco_cycle_secure_session", Context.MODE_PRIVATE)

    fun load(): AuthSession? = runCatching {
        val packed = preferences.getString(SESSION_KEY, null) ?: return null
        val bytes = Base64.decode(packed, Base64.NO_WRAP)
        val ivSize = bytes[0].toInt() and 0xff
        val iv = bytes.copyOfRange(1, 1 + ivSize)
        val ciphertext = bytes.copyOfRange(1 + ivSize, bytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        val json = JSONObject(String(cipher.doFinal(ciphertext), Charsets.UTF_8))
        AuthSession(
            accessToken = json.getString("access"),
            refreshToken = json.getString("refresh"),
            email = json.getString("email"),
            userId = json.getString("userId"),
            expiresAtEpochSeconds = json.getLong("expiresAt"),
        )
    }.getOrElse {
        clear()
        null
    }

    fun save(session: AuthSession) {
        val json = JSONObject()
            .put("access", session.accessToken)
            .put("refresh", session.refreshToken)
            .put("email", session.email)
            .put("userId", session.userId)
            .put("expiresAt", session.expiresAtEpochSeconds)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(json.toString().toByteArray(Charsets.UTF_8))
        val packed = byteArrayOf(cipher.iv.size.toByte()) + cipher.iv + encrypted
        preferences.edit().putString(SESSION_KEY, Base64.encodeToString(packed, Base64.NO_WRAP)).apply()
    }

    fun clear() {
        preferences.edit().remove(SESSION_KEY).apply()
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build(),
            )
            generateKey()
        }
    }

    private companion object {
        const val SESSION_KEY = "encrypted_session"
        const val KEY_ALIAS = "eco_cycle_auth_session_key"
    }
}
