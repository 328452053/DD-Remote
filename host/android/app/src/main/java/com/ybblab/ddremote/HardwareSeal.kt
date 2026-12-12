// SPDX-FileCopyrightText: 2026 ybblab
// SPDX-License-Identifier: Apache-2.0

package com.ybblab.ddremote

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

/**
 * Signs bytes with an HMAC key made inside the phone's Android Keystore (StrongBox when the phone has one). The key
 * cannot be read out, so what it signs can only be checked on this phone.
 */
class HardwareSeal(
    private val alias: String,
    private val loadExisting: () -> SecretKey? = { loadKeystoreKey(alias) },
    private val generateKey: (strongBox: Boolean) -> SecretKey = { generateKeystoreKey(alias, it) },
) : (ByteArray) -> ByteArray {
    private val signingKey by lazy { key() }

    override fun invoke(data: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").apply { init(signingKey) }.doFinal(data)

    internal fun key(): SecretKey {
        loadExisting()?.let { return it }
        return try {
            generateKey(true)
        } catch (error: Exception) {
            runCatching { Log.w(TAG, "StrongBox key generation unavailable (${error.javaClass.simpleName}); falling back to TEE") }
            generateKey(false)
        }
    }

    private companion object {
        const val TAG = "DDRemote"
        const val KEYSTORE = "AndroidKeyStore"

        fun loadKeystoreKey(alias: String): SecretKey? {
            val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            return store.getKey(alias, null) as? SecretKey
        }

        fun generateKeystoreKey(alias: String, strongBox: Boolean): SecretKey =
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, KEYSTORE).apply {
                init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN).setIsStrongBoxBacked(strongBox).build())
            }.generateKey()
    }
}
