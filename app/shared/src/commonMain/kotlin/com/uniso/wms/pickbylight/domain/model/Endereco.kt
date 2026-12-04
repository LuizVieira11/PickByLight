package com.uniso.wms.pickbylight.domain.model

/** Endereço físico como o operador o lê: "Estante · Prateleira · Posição". */
fun formatarEndereco(estante: Estante?, prateleira: Prateleira?, posicaoCodigo: String): String {
    val estanteStr = estante?.nome?.takeIf { it.isNotBlank() } ?: estante?.codigo ?: "Estante"
    val prateleiraStr = prateleira?.codigo?.takeIf { it.isNotBlank() } ?: "Prat"
    return "$estanteStr · $prateleiraStr · $posicaoCodigo"
}

/** `null` quando a posição não existe; cada tela decide o texto desse caso. */
fun formatarEndereco(
    posicaoId: String,
    posicoes: List<Posicao>,
    prateleiras: List<Prateleira>,
    estantes: List<Estante>
): String? {
    val posicao = posicoes.find { it.id == posicaoId } ?: return null
    val prateleira = prateleiras.find { it.id == posicao.prateleiraId }
    return formatarEndereco(estantes.find { it.id == prateleira?.estanteId }, prateleira, posicao.codigo)
}
