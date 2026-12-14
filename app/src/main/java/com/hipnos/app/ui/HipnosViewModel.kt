package com.hipnos.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hipnos.app.data.BancoHipnos
import com.hipnos.app.data.Preferencias
import com.hipnos.app.data.RepositorioNoites
import com.hipnos.app.domain.Noite
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

/** Aviso mostrado na Hoje depois de gravar uma noite. */
data class NoiteGravada(val minutos: Int, val atualizada: Boolean)

/** Estado compartilhado pelas telas: meta, noites, o dia de hoje e os avisos pendentes. */
class HipnosViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencias = Preferencias(application)
    private val repositorio = RepositorioNoites(BancoHipnos.obter(application).noiteDao())

    /** Null enquanto o banco ainda não respondeu. */
    val noites: StateFlow<List<Noite>?> =
        repositorio.noites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _meta = MutableStateFlow(preferencias.metaMinutos)
    val meta = _meta.asStateFlow()

    private val _boasVindasVistas = MutableStateFlow(preferencias.boasVindasVistas)
    val boasVindasVistas = _boasVindasVistas.asStateFlow()

    private val _hoje = MutableStateFlow(LocalDate.now())
    val hoje = _hoje.asStateFlow()

    private val _metaSalva = MutableStateFlow(false)
    val metaSalva = _metaSalva.asStateFlow()

    private val _noiteGravada = MutableStateFlow<NoiteGravada?>(null)
    val noiteGravada = _noiteGravada.asStateFlow()

    /** O app pode ficar aberto de um dia para o outro. */
    fun atualizarHoje() {
        _hoje.value = LocalDate.now()
    }

    fun marcarBoasVindas() {
        preferencias.boasVindasVistas = true
        _boasVindasVistas.value = true
    }

    fun salvarMeta(minutos: Int) {
        preferencias.metaMinutos = minutos
        _meta.value = minutos
        _metaSalva.value = true
    }

    fun metaSalvaMostrada() {
        _metaSalva.value = false
    }

    fun anunciarNoite(aviso: NoiteGravada) {
        _noiteGravada.value = aviso
    }

    fun fecharAvisoDaNoite() {
        _noiteGravada.value = null
    }
}
