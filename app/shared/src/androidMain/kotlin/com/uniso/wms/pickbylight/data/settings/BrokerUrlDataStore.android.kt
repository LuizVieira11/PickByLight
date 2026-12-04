package com.uniso.wms.pickbylight.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.uniso.wms.pickbylight.data.mqtt.MqttProtocolMode
import com.uniso.wms.pickbylight.util.generateUUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

actual object BrokerUrlDataStore {
    private val KEY_BROKER_URL = stringPreferencesKey("mqtt_broker_url")
    private val KEY_PROTOCOL_MODE = stringPreferencesKey("mqtt_protocol_mode")
    private val KEY_CLIENT_ID = stringPreferencesKey("mqtt_client_id")
    private val KEY_ESP_INVENTORY = stringPreferencesKey("mqtt_esp_inventory_json")
    private val KEY_TAGS_NFC = stringPreferencesKey("wms_tags_nfc_json")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val clientIdMutex = Mutex()

    @Volatile
    private var dataStoreInstance: DataStore<Preferences>? = null
    private val dataStoreHolder = MutableStateFlow<DataStore<Preferences>?>(null)

    // Espelhos reativos sincronizados com o DataStore (e fallback para testes unitários sem Context Android)
    private val memoryMirror = MutableStateFlow<String?>(null)
    private val memoryProtocolMode = MutableStateFlow(MqttProtocolMode.AUTO)

    @Volatile
    private var memoryClientId: String? = null

    @Volatile
    private var memoryEspInventoryJson: String? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    private val sharedBrokerUrlFlow: Flow<String?> = dataStoreHolder
        .flatMapLatest { ds ->
            if (ds != null) {
                ds.data.map { prefs ->
                    val fromDisk = prefs[KEY_BROKER_URL]?.takeIf { it.isNotBlank() }
                    if (fromDisk != null) {
                        memoryMirror.value = fromDisk
                    }
                    fromDisk ?: memoryMirror.value
                }
            } else {
                memoryMirror
            }
        }
        .distinctUntilChanged()

    fun init(context: Context) {
        val ds = dataStoreInstance ?: synchronized(this) {
            dataStoreInstance ?: PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(context.applicationContext.filesDir, "datastore/wms_mqtt_settings.preferences_pb") }
            ).also { created ->
                dataStoreInstance = created
                dataStoreHolder.value = created
                scope.launch {
                    created.data.map { prefs -> prefs[KEY_BROKER_URL] }.collect { saved ->
                        if (!saved.isNullOrBlank()) {
                            memoryMirror.value = saved
                        }
                    }
                }
            }
        }
        dataStoreHolder.value = ds
        scope.launch {
            val initial = ds.data.map { it[KEY_BROKER_URL] }.first()
            if (!initial.isNullOrBlank()) {
                memoryMirror.value = initial
            }
        }
    }

    actual fun getBrokerUrl(): Flow<String?> = sharedBrokerUrlFlow

    actual suspend fun saveBrokerUrl(url: String) {
        val clean = url.trim()
        memoryMirror.value = clean.ifBlank { null }
        dataStoreInstance?.edit { prefs ->
            if (clean.isBlank()) {
                prefs.remove(KEY_BROKER_URL)
            } else {
                prefs[KEY_BROKER_URL] = clean
            }
        }
    }

    actual suspend fun getSavedBrokerUrl(): String? {
        val ds = dataStoreInstance
        if (ds != null) {
            val fromDisk = ds.data.map { it[KEY_BROKER_URL] }.first()
            if (!fromDisk.isNullOrBlank()) {
                memoryMirror.value = fromDisk
                return fromDisk
            }
        }
        return memoryMirror.value
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val sharedProtocolModeFlow: Flow<MqttProtocolMode> = dataStoreHolder
        .flatMapLatest { ds ->
            if (ds != null) {
                ds.data.map { prefs ->
                    val parsed = parseProtocolMode(prefs[KEY_PROTOCOL_MODE])
                    memoryProtocolMode.value = parsed
                    parsed
                }
            } else {
                memoryProtocolMode
            }
        }
        .distinctUntilChanged()

    actual fun getProtocolMode(): Flow<MqttProtocolMode> = sharedProtocolModeFlow

    actual suspend fun saveProtocolMode(mode: MqttProtocolMode) {
        memoryProtocolMode.value = mode
        dataStoreInstance?.edit { prefs ->
            prefs[KEY_PROTOCOL_MODE] = mode.name
        }
    }

    actual suspend fun getSavedProtocolMode(): MqttProtocolMode {
        val ds = dataStoreInstance
        if (ds != null) {
            val parsed = parseProtocolMode(ds.data.map { it[KEY_PROTOCOL_MODE] }.first())
            memoryProtocolMode.value = parsed
            return parsed
        }
        return memoryProtocolMode.value
    }

    actual suspend fun getOrCreateClientId(): String = clientIdMutex.withLock {
        val ds = dataStoreInstance
        if (ds != null) {
            val fromDisk = ds.data.map { it[KEY_CLIENT_ID] }.first()?.takeIf { it.isNotBlank() }
            if (fromDisk != null) {
                memoryClientId = fromDisk
                return@withLock fromDisk
            }
            val generated = "wms_mobile_${generateUUID()}"
            ds.edit { prefs -> prefs[KEY_CLIENT_ID] = generated }
            memoryClientId = generated
            return@withLock generated
        }
        memoryClientId ?: "wms_mobile_${generateUUID()}".also { memoryClientId = it }
    }

    actual suspend fun saveEspInventoryJson(rawJson: String) {
        val clean = rawJson.trim()
        memoryEspInventoryJson = clean.ifBlank { null }
        dataStoreInstance?.edit { prefs ->
            if (clean.isBlank()) {
                prefs.remove(KEY_ESP_INVENTORY)
            } else {
                prefs[KEY_ESP_INVENTORY] = clean
            }
        }
    }

    actual suspend fun getSavedEspInventoryJson(): String? {
        val ds = dataStoreInstance
        if (ds != null) {
            val fromDisk = ds.data.map { it[KEY_ESP_INVENTORY] }.first()?.takeIf { it.isNotBlank() }
            if (fromDisk != null) {
                memoryEspInventoryJson = fromDisk
                return fromDisk
            }
        }
        return memoryEspInventoryJson
    }

    // Só Android (o Wasm não persiste tags). Chave ausente = nunca persistido; exceções sobem ao repositório.
    suspend fun saveTagsNfcJson(rawJson: String) {
        tagsStore().edit { prefs -> prefs[KEY_TAGS_NFC] = rawJson }
    }

    suspend fun getSavedTagsNfcJson(): String? = tagsStore().data.map { it[KEY_TAGS_NFC] }.first()

    // Falhar aqui bloqueia a escrita no repositório; devolver null faria o seed sobrescrever o disco.
    private fun tagsStore(): DataStore<Preferences> =
        checkNotNull(dataStoreInstance) { "BrokerUrlDataStore.init não foi chamado" }

    private fun parseProtocolMode(raw: String?): MqttProtocolMode =
        MqttProtocolMode.entries.firstOrNull { it.name == raw } ?: MqttProtocolMode.AUTO
}
