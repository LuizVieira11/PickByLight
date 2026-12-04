package com.uniso.wms.pickbylight.data.repository

import com.uniso.wms.pickbylight.domain.model.TagNFC
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** ESPECIFICACAO 3.2 Vinculação NFC: o vínculo (TagNFC) sobrevive ao reinício do app. */
class TagsNfcPersistenceTest {

    private var salvo: String? = null
    private var salvamentos = 0

    private fun repo() = InMemoryWmsRepository(
        tagsLoader = { salvo },
        tagsSaver = { salvo = it; salvamentos++ }
    )

    private val uidSeed09 = "04:A1:2B:3C:4D:5E:09" // POS_A3_03

    // ESPECIFICACAO 3.2 Vinculação NFC (regressão: tags voltavam ao seed)
    @Test
    fun vinculoSobreviveAoRestart() = runTest {
        val primeiro = repo()
        assertTrue(primeiro.desvincularTag(uidSeed09).isSuccess)
        assertTrue(primeiro.vincularTag(TagNFC("04:AA:BB:CC:DD:EE:01", "POS_A3_03", 1L)).isSuccess)

        val tags = repo().getTagsNFC().first()

        assertEquals(9, tags.size)
        assertEquals("POS_A3_03", tags.find { it.uid == "04:AA:BB:CC:DD:EE:01" }?.posicaoId)
        assertTrue(tags.none { it.uid == uidSeed09 })
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: sem nada salvo, vale o seed e ler não grava
    @Test
    fun semPersistenciaUsaSeed() = runTest {
        assertEquals(9, repo().getTagsNFC().first().size)
        assertEquals(0, salvamentos)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: lista vazia salva não volta ao seed
    @Test
    fun listaVaziaPersistidaNaoReseeda() = runTest {
        val primeiro = repo()
        primeiro.getTagsNFC().first().forEach { assertTrue(primeiro.desvincularTag(it.uid).isSuccess) }

        assertEquals(0, repo().getTagsNFC().first().size)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: o reset dos dados demo regrava o seed
    @Test
    fun resetarDadosDemoRestauraEPersisteSeed() = runTest {
        val primeiro = repo()
        primeiro.desvincularTag(uidSeed09)
        assertTrue(primeiro.resetarDadosDemo().isSuccess)

        assertEquals(9, repo().getTagsNFC().first().size)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: escrever antes de ler não sobrescreve o disco com o seed
    @Test
    fun cargaAconteceAntesDaPrimeiraEscrita() = runTest {
        salvo = TagsNfcCodec.encode(listOf(TagNFC("04:11:22:33:44:55:66", "POS_A1_01", 1)))

        val res = repo().vincularTag(TagNFC("04:AA:BB:CC:DD:EE:02", "POS_A3_03", 2))

        assertTrue(res.isSuccess)
        assertEquals(
            listOf("04:11:22:33:44:55:66", "04:AA:BB:CC:DD:EE:02"),
            TagsNfcCodec.decode(salvo)?.map { it.uid }
        )
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: conteúdo ilegível cai no seed
    @Test
    fun jsonCorrompidoOuVersaoDesconhecidaUsaSeed() = runTest {
        salvo = "{lixo"
        assertEquals(9, repo().getTagsNFC().first().size)

        salvo = "{\"v\":99,\"tags\":[]}"
        assertEquals(9, repo().getTagsNFC().first().size)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: UID inválido ou duplicado não entra
    @Test
    fun entradasInvalidasSaoDescartadas() {
        val raw = """{"v":1,"tags":[
            {"uid":"XYZ","posicaoId":"POS_A1_01","dataVinculo":1},
            {"uid":"04:11:22:33:44:55:66","posicaoId":"POS_A1_02","dataVinculo":2},
            {"uid":"04112233445566","posicaoId":"POS_A1_03","dataVinculo":3}
        ]}"""

        val tags = TagsNfcCodec.decode(raw)

        assertEquals(listOf(TagNFC("04:11:22:33:44:55:66", "POS_A1_02", 2)), tags)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: falha de gravação não muda a memória
    @Test
    fun falhaAoSalvarNaoAlteraMemoria() = runTest {
        var falhar = false
        val repository = InMemoryWmsRepository(
            tagsLoader = { salvo },
            tagsSaver = { if (falhar) throw RuntimeException("disco cheio") else salvo = it }
        )
        assertTrue(repository.desvincularTag(uidSeed09).isSuccess)
        falhar = true

        val res = repository.vincularTag(TagNFC("04:AA:BB:CC:DD:EE:01", "POS_A3_03", 1L))

        assertTrue(res.isFailure)
        assertNotNull(res.exceptionOrNull()?.message?.takeIf { it.startsWith("Não foi possível salvar") })
        assertNull(repository.getTagByUid("04:AA:BB:CC:DD:EE:01"))
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: sem conseguir ler o disco, nada é sobrescrito
    @Test
    fun falhaAoCarregarBloqueiaEscrita() = runTest {
        val repository = InMemoryWmsRepository(
            tagsLoader = { throw RuntimeException("leitura") },
            tagsSaver = { salvamentos++ }
        )

        val res = repository.vincularTag(TagNFC("04:AA:BB:CC:DD:EE:01", "POS_A3_03", 1L))

        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull()?.message?.startsWith("Não foi possível ler") == true)
        assertEquals(0, salvamentos)
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: falha de leitura não responde com o vínculo do seed
    @Test
    fun falhaAoCarregarNaoDevolveTagDoSeed() = runTest {
        val repository = InMemoryWmsRepository(tagsLoader = { throw RuntimeException("leitura") })

        assertNull(repository.getTagByUid(uidSeed09))
        assertNull(repository.getTagByPosicaoId("POS_A3_03"))
    }

    // ESPECIFICACAO 3.2 Vinculação NFC: reset que não grava não muda a memória
    @Test
    fun resetQueNaoGravaNaoAlteraMemoria() = runTest {
        var falhar = false
        val repository = InMemoryWmsRepository(
            tagsLoader = { salvo },
            tagsSaver = { if (falhar) throw RuntimeException("disco cheio") else salvo = it }
        )
        assertTrue(repository.desvincularTag(uidSeed09).isSuccess)
        falhar = true

        assertTrue(repository.resetarDadosDemo().isFailure)
        assertNull(repository.getTagByUid(uidSeed09))
        assertEquals(8, repository.getTagsNFC().first().size)
    }
}
