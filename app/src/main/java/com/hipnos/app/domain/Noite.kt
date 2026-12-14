package com.hipnos.app.domain

import java.time.LocalDate
import java.time.LocalTime

/** Uma noite pertence à data em que a pessoa acordou. */
data class Noite(
    val data: LocalDate,
    val dormiu: LocalTime,
    val acordou: LocalTime,
) {
    /** Calculada na hora, nunca gravada. */
    val minutos: Int get() = duracaoMinutos(dormiu, acordou) ?: 0
}
