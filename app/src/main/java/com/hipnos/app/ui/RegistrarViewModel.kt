package com.hipnos.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.hipnos.app.data.BancoHipnos
import com.hipnos.app.data.RepositorioNoites
import com.hipnos.app.domain.ErroNoite
import com.hipnos.app.domain.Noite
import com.hipnos.app.domain.validarNoite
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Formulário de uma noite. Tudo o que foi digitado fica no SavedStateHandle,
 * então sobrevive à rotação e ao sistema encerrando o app em segundo plano.
 */
class RegistrarViewModel(application: Application, private val estado: SavedStateHandle) :
    AndroidViewModel(application) {

    private val repositorio = RepositorioNoites(BancoHipnos.obter(application).noiteDao())

    /** Editando, a data fica travada e salvar atualiza sem perguntar. */
    val editando: Boolean = estado[EDITAR] ?: false

    val data = estado.getStateFlow(DATA, LocalDate.now().toString())
    val dormiu = estado.getStateFlow<String?>(DORMIU, null)
    val acordou = estado.getStateFlow<String?>(ACORDOU, null)
    val tentouSalvar = estado.getStateFlow(TENTOU, false)

    private val _noiteParaSubstituir = MutableStateFlow<Noite?>(null)
    val noiteParaSubstituir = _noiteParaSubstituir.asStateFlow()

    private val _gravada = MutableStateFlow<NoiteGravada?>(null)
    val gravada = _gravada.asStateFlow()

    private var salvando = false

    init {
        if (editando && dormiu.value == null) {
            viewModelScope.launch {
                repositorio.daData(LocalDate.parse(data.value))?.let {
                    estado[DORMIU] = it.dormiu.toString()
                    estado[ACORDOU] = it.acordou.toString()
                }
            }
        }
    }

    fun escolherData(nova: LocalDate) {
        estado[DATA] = nova.toString()
    }

    fun escolherDormiu(hora: LocalTime) {
        estado[DORMIU] = hora.toString()
    }

    fun escolherAcordou(hora: LocalTime) {
        estado[ACORDOU] = hora.toString()
    }

    fun salvar() {
        estado[TENTOU] = true
        val noite = noitePronta() ?: return
        if (salvando) return
        salvando = true
        viewModelScope.launch {
            val existente = repositorio.daData(noite.data)
            if (existente != null && !editando) {
                _noiteParaSubstituir.value = existente
                salvando = false
            } else {
                gravar(noite, atualizada = existente != null)
            }
        }
    }

    fun confirmarSubstituicao() {
        _noiteParaSubstituir.value = null
        val noite = noitePronta() ?: return
        viewModelScope.launch { gravar(noite, atualizada = true) }
    }

    fun cancelarSubstituicao() {
        _noiteParaSubstituir.value = null
    }

    /** A noite digitada, só se passar em todas as validações. */
    private fun noitePronta(): Noite? {
        val dia = LocalDate.parse(data.value)
        val inicio = dormiu.value?.let(LocalTime::parse)
        val fim = acordou.value?.let(LocalTime::parse)
        val erro: ErroNoite? = validarNoite(dia, inicio, fim, LocalDateTime.now())
        return if (erro == null) Noite(dia, inicio!!, fim!!) else null
    }

    private suspend fun gravar(noite: Noite, atualizada: Boolean) {
        repositorio.salvar(noite)
        _gravada.value = NoiteGravada(noite.minutos, atualizada)
    }

    companion object {
        const val DATA = "data"
        const val EDITAR = "editar"
        private const val DORMIU = "dormiu"
        private const val ACORDOU = "acordou"
        private const val TENTOU = "tentou"
    }
}
