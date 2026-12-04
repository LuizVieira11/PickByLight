package com.uniso.wms.pickbylight.domain.model

/** "Estante · Prateleira · Posição": listas e histórico mostram o código da estante (a busca casa por ele); `porNome` mostra o nome. */
fun formatarEndereco(estante: Estante?, prateleira: Prateleira?, posicaoCodigo: String, porNome: Boolean = false): String {
    val preferido = if (porNome) estante?.nome else estante?.codigo
    val estanteStr = preferido?.takeIf { it.isNotBlank() }
        ?: (if (porNome) estante?.codigo else estante?.nome) ?: "Estante"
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
