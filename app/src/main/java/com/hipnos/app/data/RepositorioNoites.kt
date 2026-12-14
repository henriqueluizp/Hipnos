package com.hipnos.app.data

import com.hipnos.app.domain.Noite
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Traduz entre o que o banco guarda (texto e números) e o que o app usa (datas e horas). */
class RepositorioNoites(private val dao: NoiteDao) {
    val noites: Flow<List<Noite>> = dao.todas().map { lista -> lista.map { it.paraNoite() } }

    suspend fun daData(data: LocalDate): Noite? = dao.daData(data.toString())?.paraNoite()

    suspend fun salvar(noite: Noite) = dao.salvar(
        NoiteEntidade(noite.data.toString(), noite.dormiu.emMinutos(), noite.acordou.emMinutos()),
    )

    private fun NoiteEntidade.paraNoite() =
        Noite(LocalDate.parse(data), dormiuMinuto.paraHora(), acordouMinuto.paraHora())

    private fun LocalTime.emMinutos() = hour * 60 + minute

    private fun Int.paraHora() = LocalTime.of(this / 60, this % 60)
}
