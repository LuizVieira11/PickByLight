package com.uniso.wms.pickbylight.data.mqtt

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Auto-conexão uma única vez por processo: a rotação recria a Activity e o efeito do `App` roda de novo.
 * Depois disso, a retomada é manual (Ajustes).
 */
internal object MqttAutoConexao {
    private var feita = false

    suspend fun conectarUmaVez(service: MqttService) {
        if (feita) return
        feita = true
        withContext(Dispatchers.Default) { service.connect() }
    }

    internal fun resetParaTeste() {
        feita = false
    }
}
