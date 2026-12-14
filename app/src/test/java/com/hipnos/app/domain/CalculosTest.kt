package com.hipnos.app.domain

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculosTest {
    private val hoje = LocalDate.of(2026, 12, 13)

    private fun hora(texto: String) = LocalTime.parse(texto)

    private fun noite(dia: Int, dormiu: String, acordou: String) =
        Noite(LocalDate.of(2026, 12, dia), hora(dormiu), hora(acordou))

    /** A semana dos desenhos: 6 noites, 44h40, com o dia 9 vazio. */
    private val semana = listOf(
        noite(7, "23:30", "06:45"),
        noite(8, "00:10", "07:00"),
        noite(10, "22:45", "06:45"),
        noite(11, "23:50", "06:20"),
        noite(12, "00:30", "09:15"),
        noite(13, "23:20", "06:40"),
    )

    @Test
    fun duracaoAtravessaAMeiaNoite() {
        assertEquals(440, duracaoMinutos(hora("23:20"), hora("06:40")))
    }

    @Test
    fun duracaoNoMesmoDia() {
        assertEquals(410, duracaoMinutos(hora("00:10"), hora("07:00")))
    }

    @Test
    fun horariosIguaisNaoTemDuracao() {
        assertNull(duracaoMinutos(hora("23:00"), hora("23:00")))
    }

    @Test
    fun duracaoVaiDeUmMinutoAQuaseUmDia() {
        assertEquals(1, duracaoMinutos(hora("07:00"), hora("07:01")))
        assertEquals(1439, duracaoMinutos(hora("07:01"), hora("07:00")))
    }

    @Test
    fun semanaDe44h40Em6NoitesFica20MinutosAbaixo() {
        assertEquals(44 * 60 + 40, semana.sumOf { it.minutos })
        assertEquals(ResumoSemana(noites = 6, saldo = -20), resumoSemana(semana, 450, hoje))
    }

    @Test
    fun saldoExatamenteNaMeta() {
        val trocada = semana.dropLast(1) + noite(13, "23:00", "06:40")
        assertEquals(0, resumoSemana(trocada, 450, hoje).saldo)
    }

    @Test
    fun saldoAcimaDaMeta() {
        assertEquals(160, resumoSemana(semana, 420, hoje).saldo)
    }

    @Test
    fun mudarAMetaRecalculaASemana() {
        assertEquals(-200, resumoSemana(semana, 480, hoje).saldo)
    }

    @Test
    fun periodoTemHojeEOsSeisDiasAnteriores() {
        val dias = ultimosDias(hoje)
        assertEquals(7, dias.size)
        assertEquals(hoje, dias.first())
        assertEquals(LocalDate.of(2026, 12, 7), dias.last())
    }

    @Test
    fun noiteForaDoPeriodoNaoEntra() {
        val antiga = noite(6, "22:00", "08:00")
        assertEquals(ResumoSemana(6, -20), resumoSemana(semana + antiga, 450, hoje))
    }

    @Test
    fun semanaVaziaNaoContaNada() {
        assertEquals(ResumoSemana(0, 0), resumoSemana(emptyList(), 450, hoje))
    }

    @Test
    fun escalaCresceQuandoANoiteOuAMetaPassamDeDezHoras() {
        assertEquals(600, escalaDasBarras(maiorNoite = 525, meta = 450))
        assertEquals(820, escalaDasBarras(maiorNoite = 820, meta = 450))
        assertEquals(960, escalaDasBarras(maiorNoite = 500, meta = 960))
    }

    @Test
    fun formatos() {
        assertEquals("7h20", formatarDuracao(440))
        assertEquals("8h00", formatarDuracao(480))
        assertEquals("20 min", formatarDiferenca(-20))
        assertEquals("1h00", formatarDiferenca(60))
        assertEquals("3h20", formatarDiferenca(-200))
    }
}
