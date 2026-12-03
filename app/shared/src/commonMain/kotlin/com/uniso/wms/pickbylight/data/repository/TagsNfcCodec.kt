package com.uniso.wms.pickbylight.data.repository

import com.uniso.wms.pickbylight.domain.model.TagNFC
import com.uniso.wms.pickbylight.nfc.NfcController
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class PersistedTagNfc(val uid: String, val posicaoId: String, val dataVinculo: Long)

@Serializable
data class TagsNfcSnapshot(val v: Int = 1, val tags: List<PersistedTagNfc> = emptyList())

/** JSON versionado das tags NFC persistidas. */
object TagsNfcCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(tags: List<TagNFC>): String =
        json.encodeToString(TagsNfcSnapshot(tags = tags.map { PersistedTagNfc(it.uid, it.posicaoId, it.dataVinculo) }))

    /** `null` significa "usar o seed" (nada salvo ou ilegível); lista vazia é um estado válido. */
    fun decode(raw: String?): List<TagNFC>? {
        if (raw.isNullOrBlank()) return null
        return try {
            val snapshot = json.decodeFromString<TagsNfcSnapshot>(raw)
            if (snapshot.v != 1) {
                println("[TAGS_STORAGE] Versão de tags desconhecida ignorada: v=${snapshot.v}")
                return null
            }
            val validas = snapshot.tags
                .map { TagNFC(NfcController.normalizeUid(it.uid), it.posicaoId, it.dataVinculo) }
                .filter { NfcController.isValidUid(it.uid) && it.posicaoId.isNotBlank() }
                .distinctBy { it.uid }
                .distinctBy { it.posicaoId }
            if (validas.size != snapshot.tags.size) {
                println("[TAGS_STORAGE] Entradas inválidas ou duplicadas descartadas: ${snapshot.tags.size - validas.size}")
            }
            validas
        } catch (e: Exception) {
            println("[TAGS_STORAGE] JSON de tags corrompido ignorado: ${e.message}")
            null
        }
    }
}
