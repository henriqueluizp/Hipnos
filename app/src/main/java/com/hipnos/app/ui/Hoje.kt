package com.hipnos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hipnos.app.R
import com.hipnos.app.domain.Noite
import com.hipnos.app.domain.escalaDasBarras
import com.hipnos.app.domain.formatarDiferenca
import com.hipnos.app.domain.formatarDuracao
import com.hipnos.app.domain.resumoSemana
import com.hipnos.app.domain.ultimosDias
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TelaHoje(modelo: HipnosViewModel, aoRegistrar: (LocalDate, Boolean) -> Unit) {
    val noites by modelo.noites.collectAsStateWithLifecycle()
    val meta by modelo.meta.collectAsStateWithLifecycle()
    val hoje by modelo.hoje.collectAsStateWithLifecycle()
    val metaSalva by modelo.metaSalva.collectAsStateWithLifecycle()
    val noiteGravada by modelo.noiteGravada.collectAsStateWithLifecycle()

    var minhaMetaAberta by rememberSaveable { mutableStateOf(false) }
    var diaAberto by rememberSaveable { mutableStateOf<String?>(null) }

    val avisos = remember { SnackbarHostState() }
    val textoMetaSalva = stringResource(R.string.meta_salva)
    LaunchedEffect(metaSalva) {
        if (metaSalva) {
            // Só marca como mostrada depois: mudar a chave antes cancelaria o próprio aviso.
            avisos.showSnackbar(textoMetaSalva)
            modelo.metaSalvaMostrada()
        }
    }
    val metaAtual = meta ?: return

    Scaffold(
        snackbarHost = { SnackbarHost(avisos) },
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 12.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.app_name),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                )
                TextButton(onClick = { minhaMetaAberta = true }) {
                    Text(stringResource(R.string.minha_meta), fontSize = 14.sp)
                }
            }
        },
        bottomBar = {
            Box(
                Modifier
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp),
            ) {
                BotaoPrincipal(stringResource(R.string.registrar_noite), { aoRegistrar(hoje, false) })
            }
        },
    ) { margem ->
        val lista = noites ?: return@Scaffold
        Column(
            Modifier
                .fillMaxSize()
                .padding(margem)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            val periodo = ultimosDias(hoje)
            when {
                lista.isEmpty() -> Vazio(
                    tamanho = 280,
                    titulo = stringResource(R.string.sem_noites),
                    texto = stringResource(R.string.sua_meta, formatarDuracao(metaAtual)),
                )

                lista.none { it.data in periodo } -> {
                    val ultima = lista.maxBy { it.data }
                    Vazio(
                        tamanho = 200,
                        titulo = stringResource(R.string.sem_noites_periodo),
                        texto = stringResource(
                            R.string.ultima_registrada,
                            ultima.data.format(DateTimeFormatter.ofPattern("dd/MM")),
                            formatarDuracao(ultima.minutos),
                        ),
                    )
                }

                else -> {
                    Saldo(lista, metaAtual, hoje, mostrarCabeca = noiteGravada == null)
                    Spacer(Modifier.height(24.dp))
                    ListaDaSemana(
                        noites = lista,
                        meta = metaAtual,
                        hoje = hoje,
                        aoAbrir = { diaAberto = it.toString() },
                        aoRegistrar = { aoRegistrar(it, false) },
                    )
                }
            }
        }
    }

    if (minhaMetaAberta) {
        PainelMinhaMeta(
            metaAtual = metaAtual,
            aoSalvar = {
                modelo.salvarMeta(it)
                minhaMetaAberta = false
            },
            aoFechar = { minhaMetaAberta = false },
        )
    }

    val noiteDoDia = diaAberto?.let { dia -> noites?.firstOrNull { it.data.toString() == dia } }
    if (noiteDoDia != null) {
        PainelDetalhe(
            noite = noiteDoDia,
            meta = metaAtual,
            aoEditar = {
                diaAberto = null
                aoRegistrar(noiteDoDia.data, true)
            },
            aoFechar = { diaAberto = null },
        )
    }

    noiteGravada?.let { PainelNoiteSalva(it, modelo::fecharAvisoDaNoite) }
}

@Composable
private fun Vazio(tamanho: Int, titulo: String, texto: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(if (tamanho > 200) 48.dp else 80.dp))
        Mascote(R.drawable.hipnos_dormindo, tamanho.dp)
        Spacer(Modifier.height(32.dp))
        Text(titulo, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        Text(
            texto,
            Modifier.padding(top = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Saldo(noites: List<Noite>, meta: Int, hoje: LocalDate, mostrarCabeca: Boolean) {
    val resumo = resumoSemana(noites, meta, hoje)
    val valor = if (resumo.saldo == 0) stringResource(R.string.na_meta) else formatarDiferenca(resumo.saldo)
    val frase = when {
        resumo.saldo == 0 -> R.plurals.exatamente_em
        resumo.saldo < 0 -> R.plurals.abaixo_em
        else -> R.plurals.acima_em
    }
    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(valor, style = MaterialTheme.typography.displayMedium)
            Text(
                pluralStringResource(frase, resumo.noites, resumo.noites),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (mostrarCabeca) Mascote(R.drawable.hipnos_cabeca, 72.dp)
    }
}

@Composable
private fun ListaDaSemana(
    noites: List<Noite>,
    meta: Int,
    hoje: LocalDate,
    aoAbrir: (LocalDate) -> Unit,
    aoRegistrar: (LocalDate) -> Unit,
) {
    val porData = noites.associateBy { it.data }
    val dias = ultimosDias(hoje)
    val ultima = noites.maxOfOrNull { it.data }
    val escala = escalaDasBarras(dias.mapNotNull { porData[it]?.minutos }.maxOrNull() ?: 0, meta)
    val fracaoDaMeta = meta.toFloat() / escala

    // As colunas laterais crescem junto com a fonte do sistema para nada ser cortado.
    val ampliacao = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val colunaDia = 72.dp * ampliacao
    val colunaValor = 72.dp * ampliacao

    Row {
        Spacer(Modifier.width(colunaDia))
        Text(
            stringResource(R.string.legenda_meta, formatarDuracao(meta)),
            Modifier
                .weight(1f)
                .layout { medivel, limites ->
                    val texto = medivel.measure(limites.copy(minWidth = 0))
                    val x = (limites.maxWidth * fracaoDaMeta - texto.width / 2f).toInt()
                    layout(limites.maxWidth, texto.height) {
                        texto.place(x.coerceIn(0, (limites.maxWidth - texto.width).coerceAtLeast(0)), 0)
                    }
                },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.width(colunaValor))
    }

    val diasCurtos = stringArrayResource(R.array.dias_curtos)
    val diasLongos = stringArrayResource(R.array.dias_longos)
    val meses = stringArrayResource(R.array.meses)
    val cores = MaterialTheme.colorScheme

    dias.forEach { dia ->
        val noite = porData[dia]
        val destaque = noite != null && dia == ultima
        val falado = "${diasLongos[dia.dayOfWeek.value - 1]}, ${dia.dayOfMonth} de ${meses[dia.monthValue - 1]}"
        val descricao =
            if (noite == null) stringResource(R.string.linha_sem_noite, falado)
            else stringResource(R.string.linha_com_noite, falado, formatarDuracao(noite.minutos))

        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable { if (noite == null) aoRegistrar(dia) else aoAbrir(dia) }
                .semantics { contentDescription = descricao },
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .clearAndSetSemantics {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${diasCurtos[dia.dayOfWeek.value - 1]} ${"%02d".format(dia.dayOfMonth)}",
                    Modifier.width(colunaDia),
                    color = if (destaque) cores.onSurface else cores.onSurfaceVariant,
                    fontWeight = if (destaque) FontWeight.Medium else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .drawBehind {
                            val x = size.width * fracaoDaMeta
                            drawLine(
                                cores.outline,
                                Offset(x, 0f),
                                Offset(x, size.height),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
                            )
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (noite == null) {
                        // Fundo próprio para a linha da meta não atravessar o texto.
                        Text(
                            stringResource(R.string.sem_registro),
                            Modifier
                                .background(cores.background)
                                .padding(end = 4.dp, top = 2.dp, bottom = 2.dp),
                            color = cores.onSurfaceVariant,
                            fontSize = 13.sp,
                        )
                    } else {
                        Box(
                            Modifier
                                .fillMaxWidth(noite.minutos.toFloat() / escala)
                                .height(3.dp)
                                .background(if (destaque) cores.primary else cores.onSurface, CircleShape),
                        )
                    }
                }
                if (noite == null) {
                    Text(
                        stringResource(R.string.registrar),
                        Modifier.width(colunaValor),
                        color = cores.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                    )
                } else {
                    Text(
                        formatarDuracao(noite.minutos),
                        Modifier.width(colunaValor),
                        fontSize = 18.sp,
                        fontWeight = if (destaque) FontWeight.Medium else FontWeight.Light,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}
