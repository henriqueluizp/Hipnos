package com.hipnos.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hipnos.app.R
import com.hipnos.app.domain.ErroNoite
import com.hipnos.app.domain.MINUTOS_DE_NOITE_LONGA
import com.hipnos.app.domain.duracaoMinutos
import com.hipnos.app.domain.formatarDuracao
import com.hipnos.app.domain.validarNoite
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class Seletor { NENHUM, DATA, DORMIU, ACORDOU }

@Composable
fun TelaRegistrar(
    aoVoltar: () -> Unit,
    aoGravar: (NoiteGravada) -> Unit,
    modelo: RegistrarViewModel = viewModel(),
) {
    val textoData by modelo.data.collectAsStateWithLifecycle()
    val textoDormiu by modelo.dormiu.collectAsStateWithLifecycle()
    val textoAcordou by modelo.acordou.collectAsStateWithLifecycle()
    val tentouSalvar by modelo.tentouSalvar.collectAsStateWithLifecycle()
    val paraSubstituir by modelo.noiteParaSubstituir.collectAsStateWithLifecycle()
    val gravada by modelo.gravada.collectAsStateWithLifecycle()
    var seletor by rememberSaveable { mutableStateOf(Seletor.NENHUM) }

    LaunchedEffect(gravada) { gravada?.let(aoGravar) }

    val data = LocalDate.parse(textoData)
    val diasCurtos = stringArrayResource(R.array.dias_curtos)
    val dataEscrita = "${diasCurtos[data.dayOfWeek.value - 1]}, ${data.format(DateTimeFormatter.ofPattern("dd/MM"))}"
    val dormiu = textoDormiu?.let(LocalTime::parse)
    val acordou = textoAcordou?.let(LocalTime::parse)
    val duracao = if (dormiu != null && acordou != null) duracaoMinutos(dormiu, acordou) else null
    val problema = validarNoite(data, dormiu, acordou, LocalDateTime.now())
    // Hora que falta só vira erro depois de tocar em salvar; os outros aparecem na hora.
    val erro = problema?.takeIf {
        tentouSalvar || (it != ErroNoite.FALTA_DORMIU && it != ErroNoite.FALTA_ACORDOU)
    }

    Scaffold(
        topBar = { Barra(aoVoltar) },
        bottomBar = {
            Box(
                Modifier
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp),
            ) {
                BotaoPrincipal(stringResource(R.string.salvar_noite), modelo::salvar)
            }
        },
    ) { margem ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margem)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Linha(
                rotulo = stringResource(R.string.acordei_em),
                valor = dataEscrita,
                erro = erro == ErroNoite.DATA_FUTURA,
                aoTocar = if (modelo.editando) null else ({ seletor = Seletor.DATA }),
            )
            Linha(
                rotulo = stringResource(R.string.dormi_as),
                valor = dormiu?.comoTexto(),
                erro = erro == ErroNoite.FALTA_DORMIU || erro == ErroNoite.HORARIOS_IGUAIS,
                aoTocar = { seletor = Seletor.DORMIU },
            )
            Linha(
                rotulo = stringResource(R.string.acordei_as),
                valor = acordou?.comoTexto(),
                erro = erro == ErroNoite.FALTA_ACORDOU || erro == ErroNoite.HORARIOS_IGUAIS ||
                    erro == ErroNoite.HORA_NAO_CHEGOU,
                aoTocar = { seletor = Seletor.ACORDOU },
            )
            HorizontalDivider(Modifier.padding(top = 8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.duracao),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    duracao?.let(::formatarDuracao) ?: stringResource(R.string.sem_duracao),
                    color = if (duracao == null) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.displayMedium,
                )
            }

            if (erro != null) {
                Mensagem(stringResource(erro.mensagem()))
            }
            // Com um erro na tela o aviso sai: primeiro a pessoa corrige o que impede salvar.
            if (erro == null && duracao != null && duracao > MINUTOS_DE_NOITE_LONGA) {
                Mensagem(stringResource(R.string.aviso_longa), MaterialTheme.colorScheme.primary)
            }
            if (erro == ErroNoite.HORARIOS_IGUAIS || erro == ErroNoite.HORA_NAO_CHEGOU) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Mascote(R.drawable.hipnos_confuso, 170.dp)
                }
            }
        }
    }

    when (seletor) {
        Seletor.DATA -> DialogoData(
            atual = data,
            aoEscolher = {
                modelo.escolherData(it)
                seletor = Seletor.NENHUM
            },
            aoCancelar = { seletor = Seletor.NENHUM },
        )

        Seletor.DORMIU -> DialogoHora(
            titulo = stringResource(R.string.titulo_hora_dormiu),
            inicial = dormiu ?: LocalTime.of(23, 0),
            aoEscolher = {
                modelo.escolherDormiu(it)
                seletor = Seletor.NENHUM
            },
            aoCancelar = { seletor = Seletor.NENHUM },
        )

        Seletor.ACORDOU -> DialogoHora(
            titulo = stringResource(R.string.titulo_hora_acordou),
            inicial = acordou ?: LocalTime.of(7, 0),
            aoEscolher = {
                modelo.escolherAcordou(it)
                seletor = Seletor.NENHUM
            },
            aoCancelar = { seletor = Seletor.NENHUM },
        )

        Seletor.NENHUM -> Unit
    }

    val salva = paraSubstituir
    if (salva != null && dormiu != null && acordou != null) {
        DialogoSubstituir(
            salva = salva,
            dormiu = dormiu,
            acordou = acordou,
            data = dataEscrita,
            aoSubstituir = modelo::confirmarSubstituicao,
            aoCancelar = modelo::cancelarSubstituicao,
        )
    }
}

private fun ErroNoite.mensagem() = when (this) {
    ErroNoite.DATA_FUTURA -> R.string.erro_data_futura
    ErroNoite.FALTA_DORMIU -> R.string.erro_falta_dormiu
    ErroNoite.FALTA_ACORDOU -> R.string.erro_falta_acordou
    ErroNoite.HORARIOS_IGUAIS -> R.string.erro_horarios_iguais
    ErroNoite.HORA_NAO_CHEGOU -> R.string.erro_hora_nao_chegou
}

/** Seta e título na mesma linha, com 16dp entre os dois. */
@Composable
private fun Barra(aoVoltar: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 64.dp)
            .padding(start = 12.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = aoVoltar) {
            Icon(painterResource(R.drawable.ic_voltar), stringResource(R.string.voltar))
        }
        // O botão de 48dp já deixa 12dp depois do desenho de 24dp; faltam 4dp para os 16dp.
        Spacer(Modifier.width(4.dp))
        Text(
            stringResource(R.string.registrar_noite),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

/** Sem [aoTocar], a linha fica travada (data durante a edição). */
@Composable
private fun Linha(rotulo: String, valor: String?, erro: Boolean, aoTocar: (() -> Unit)?) {
    val cores = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (aoTocar != null) Modifier.clickable(role = Role.Button, onClick = aoTocar) else Modifier)
            .semantics(mergeDescendants = true) {}
            .heightIn(min = 72.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rotulo, color = if (erro) cores.error else cores.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Text(
            valor ?: stringResource(R.string.sem_hora),
            Modifier
                .weight(1f)
                .padding(start = 12.dp),
            color = when {
                erro -> cores.error
                valor == null -> cores.onSurfaceVariant
                else -> cores.onSurface
            },
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.End,
        )
        if (aoTocar != null) {
            Icon(
                painterResource(R.drawable.ic_avancar),
                contentDescription = null,
                Modifier
                    .padding(start = 8.dp)
                    .size(20.dp),
                tint = cores.onSurfaceVariant,
            )
        } else {
            Spacer(Modifier.width(28.dp))
        }
    }
}
