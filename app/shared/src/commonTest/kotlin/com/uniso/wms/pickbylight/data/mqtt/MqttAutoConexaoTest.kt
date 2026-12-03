package com.uniso.wms.pickbylight.data.mqtt

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MqttAutoConexaoTest {

    // Cenário 7 (Rotação): recriar a tela não derruba nem refaz a conexão
    @Test
    fun conectaSoUmaVezPorProcesso() = runTest {
        MqttAutoConexao.resetParaTeste()
        val fake = FakeMqttService()

        MqttAutoConexao.conectarUmaVez(fake)
        fake.connectionState.first { it == MqttConnectionState.CONNECTED }

        fake.disconnect()
        MqttAutoConexao.conectarUmaVez(fake) // simula a rotação

        assertEquals(MqttConnectionState.DISCONNECTED, fake.connectionState.value)
    }
}
