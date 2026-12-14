package com.hipnos.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

// Limites de digitação, não recomendação de sono.
const val META_MINIMA = 60
const val META_MAXIMA = 16 * 60

enum class ErroMeta { VAZIA, MINUTOS, FAIXA }

sealed interface ResultadoMeta {
    data class Valida(val minutos: Int) : ResultadoMeta
    data class Invalida(val erro: ErroMeta) : ResultadoMeta
}

fun validarMeta(horas: String, minutos: String): ResultadoMeta {
    if (horas.isBlank() && minutos.isBlank()) return ResultadoMeta.Invalida(ErroMeta.VAZIA)
    val h = if (horas.isBlank()) 0 else horas.toIntOrNull()
    val m = if (minutos.isBlank()) 0 else minutos.toIntOrNull()
    if (h == null || m == null) return ResultadoMeta.Invalida(ErroMeta.FAIXA)
    if (m > 59) return ResultadoMeta.Invalida(ErroMeta.MINUTOS)
    val total = h * 60 + m
    return if (total in META_MINIMA..META_MAXIMA) ResultadoMeta.Valida(total)
    else ResultadoMeta.Invalida(ErroMeta.FAIXA)
}

enum class ErroNoite { DATA_FUTURA, FALTA_DORMIU, FALTA_ACORDOU, HORARIOS_IGUAIS, HORA_NAO_CHEGOU }

/** Devolve o primeiro problema, ou null se a noite pode ser salva. Mais de 12 h não é erro. */
fun validarNoite(data: LocalDate, dormiu: LocalTime?, acordou: LocalTime?, agora: LocalDateTime): ErroNoite? =
    when {
        data > agora.toLocalDate() -> ErroNoite.DATA_FUTURA
        dormiu == null -> ErroNoite.FALTA_DORMIU
        acordou == null -> ErroNoite.FALTA_ACORDOU
        dormiu == acordou -> ErroNoite.HORARIOS_IGUAIS
        data == agora.toLocalDate() && acordou > agora.toLocalTime().truncatedTo(ChronoUnit.MINUTES) ->
            ErroNoite.HORA_NAO_CHEGOU
        else -> null
    }
