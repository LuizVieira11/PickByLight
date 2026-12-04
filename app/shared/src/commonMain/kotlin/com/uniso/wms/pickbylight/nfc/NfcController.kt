package com.uniso.wms.pickbylight.nfc

import com.uniso.wms.pickbylight.util.currentTimeMillis

/**
 * Regras de UID de tag NFC (ESPECIFICACAO 3.2): normalização para XX:XX:..., validação e
 * debounce de 2 s entre leituras consecutivas da mesma tag. O hardware fica em cada plataforma.
 */
object NfcController {
    private var lastScannedUid: String? = null
    private var lastScannedTimestamp: Long = 0L

    fun normalizeUid(rawUid: String): String {
        val clean = rawUid.trim().replace("-", ":").replace(" ", ":").uppercase()
        if (!clean.contains(":") && clean.length % 2 == 0 && clean.matches(Regex("^[0-9A-F]+$"))) {
            return clean.chunked(2).joinToString(":")
        }
        return clean
    }

    fun isValidUid(uid: String): Boolean =
        normalizeUid(uid).matches(Regex("^([0-9A-F]{2}:){3,6}[0-9A-F]{2}$"))

    fun checkDebounce(uid: String, debounceMs: Long = 2000L): Boolean {
        val normalized = normalizeUid(uid)
        val now = currentTimeMillis()
        if (normalized == lastScannedUid && (now - lastScannedTimestamp) < debounceMs) {
            return false
        }
        lastScannedUid = normalized
        lastScannedTimestamp = now
        return true
    }

    fun resetDebounce() {
        lastScannedUid = null
        lastScannedTimestamp = 0L
    }
}
