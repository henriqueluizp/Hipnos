package com.hipnos.app.domain

import java.time.LocalDate
import java.time.LocalTime

const val DIAS_DO_PERIODO = 7
const val MINUTOS_DE_NOITE_LONGA = 12 * 60
private const val MINUTOS_DO_DIA = 24 * 60
private const val ESCALA_MINIMA = 10 * 60

/** Null quando os horários são iguais. Resultado negativo quer dizer que dormiu no dia anterior. */
fun duracaoMinutos(dormiu: LocalTime, acordou: LocalTime): Int? {
    val diferenca = (acordou.hour * 60 + acordou.minute) - (dormiu.hour * 60 + dormiu.minute)
    return when {
        diferenca == 0 -> null
        diferenca < 0 -> diferenca + MINUTOS_DO_DIA
        else -> diferenca
    }
}

/** Hoje e os 6 dias anteriores, do mais recente para o mais antigo. */
fun ultimosDias(hoje: LocalDate): List<LocalDate> =
    (0 until DIAS_DO_PERIODO).map { hoje.minusDays(it.toLong()) }

/** [saldo] negativo é abaixo da meta. */
data class ResumoSemana(val noites: Int, val saldo: Int)

/** Só entram na conta as noites registradas no período; dia vazio não vale zero. */
fun resumoSemana(noites: List<Noite>, meta: Int, hoje: LocalDate): ResumoSemana {
    val periodo = ultimosDias(hoje).toSet()
    val contadas = noites.filter { it.data in periodo }
    return ResumoSemana(contadas.size, contadas.sumOf { it.minutos - meta })
}

/** Quantos minutos a barra inteira representa: 10 h, ou mais se a meta ou uma noite passar disso. */
fun escalaDasBarras(maiorNoite: Int, meta: Int): Int = maxOf(ESCALA_MINIMA, maiorNoite, meta)

/** 440 vira "7h20". */
fun formatarDuracao(minutos: Int): String = "%dh%02d".format(minutos / 60, minutos % 60)

/** Diferenças menores que 1 h aparecem em minutos: "20 min". */
fun formatarDiferenca(minutos: Int): String {
    val valor = kotlin.math.abs(minutos)
    return if (valor < 60) "$valor min" else formatarDuracao(valor)
}
