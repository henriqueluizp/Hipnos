package com.hipnos.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacoesTest {
    private val agora = LocalDateTime.of(2026, 12, 13, 9, 41, 30)
    private val hoje: LocalDate = agora.toLocalDate()

    private fun validar(dormiu: String?, acordou: String?, data: LocalDate = hoje) =
        validarNoite(data, dormiu?.let(LocalTime::parse), acordou?.let(LocalTime::parse), agora)

    @Test
    fun metaValidaNosLimites() {
        assertEquals(ResultadoMeta.Valida(450), validarMeta("7", "30"))
        assertEquals(ResultadoMeta.Valida(60), validarMeta("1", "00"))
        assertEquals(ResultadoMeta.Valida(960), validarMeta("16", ""))
    }

    @Test
    fun metaVazia() {
        assertEquals(ResultadoMeta.Invalida(ErroMeta.VAZIA), validarMeta("", ""))
    }

    @Test
    fun minutosVaoAte59() {
        assertEquals(ResultadoMeta.Valida(479), validarMeta("7", "59"))
        assertEquals(ResultadoMeta.Invalida(ErroMeta.MINUTOS), validarMeta("7", "75"))
        assertEquals(ResultadoMeta.Invalida(ErroMeta.MINUTOS), validarMeta("7", "60"))
    }

    @Test
    fun metaForaDaFaixa() {
        val fora = ResultadoMeta.Invalida(ErroMeta.FAIXA)
        assertEquals(fora, validarMeta("20", "00"))
        assertEquals(fora, validarMeta("16", "01"))
        assertEquals(fora, validarMeta("0", "59"))
    }

    @Test
    fun faltaDeHora() {
        assertEquals(ErroNoite.FALTA_DORMIU, validar(null, "07:00"))
        assertEquals(ErroNoite.FALTA_ACORDOU, validar("23:00", null))
    }

    @Test
    fun horariosIguais() {
        assertEquals(ErroNoite.HORARIOS_IGUAIS, validar("23:00", "23:00"))
    }

    @Test
    fun dataFutura() {
        assertEquals(ErroNoite.DATA_FUTURA, validar("23:00", "07:00", hoje.plusDays(1)))
    }

    @Test
    fun horaDeAcordarQueAindaNaoChegou() {
        assertEquals(ErroNoite.HORA_NAO_CHEGOU, validar("02:00", "11:30"))
        assertNull(validar("02:00", "09:41"))
        assertNull(validar("02:00", "11:30", hoje.minusDays(1)))
    }

    @Test
    fun maisDe12HorasNaoBloqueia() {
        assertNull(validar("17:00", "06:40"))
    }
}
