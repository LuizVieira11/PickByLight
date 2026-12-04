package com.uniso.wms.pickbylight.domain.model

import com.uniso.wms.pickbylight.data.repository.InMemoryWmsRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** ESPECIFICACAO 3.8: o Histórico busca por código de endereço, comparando com o texto formatado. */
class EnderecoTest {

    @Test
    fun listasMostramCodigoDaEstanteECabecalhoMostraNome() = runTest {
        val repository = InMemoryWmsRepository()
        val prateleira = repository.getPrateleiraById("PRAT_A1")
        val estante = prateleira?.let { repository.getEstanteById(it.estanteId) }

        assertEquals("EST-A · PRAT-A1 · POS-01", formatarEndereco(estante, prateleira, "POS-01"))
        assertEquals("Estante Principal · PRAT-A1 · POS-01", formatarEndereco(estante, prateleira, "POS-01", porNome = true))
    }
}
