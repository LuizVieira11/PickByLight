package com.uniso.wms.pickbylight.data.mqtt

import com.uniso.wms.pickbylight.data.esp.ContractResult
import com.uniso.wms.pickbylight.data.esp.EspContract

/** Regras que o cliente real e o simulado precisam aplicar igual. */

/** Reason codes de PUBACK do MQTT 5 que mudam o tratamento da publicação. */
internal const val MQTT_REASON_NO_MATCHING_SUBSCRIBERS = 0x10
internal const val MQTT_REASON_NOT_AUTHORIZED = 0x87
internal const val MQTT_REASON_PACKET_TOO_LARGE = 0x95

internal fun requireEspId(espId: String): Result<Unit> =
    if (EspContract.ESP_ID_REGEX.matches(espId)) Result.success(Unit)
    else Result.failure(IllegalArgumentException("esp_id inválido: $espId"))

internal fun ContractResult<String>.toResult(): Result<String> = when (this) {
    is ContractResult.Valid -> Result.success(value)
    is ContractResult.Invalid -> Result.failure(IllegalArgumentException("$code: $detail"))
}
