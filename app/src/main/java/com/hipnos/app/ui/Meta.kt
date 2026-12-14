package com.hipnos.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hipnos.app.R
import com.hipnos.app.domain.ErroMeta
import com.hipnos.app.domain.ResultadoMeta
import com.hipnos.app.domain.validarMeta

/** O que a pessoa está digitando; sobrevive à rotação. */
private class FormularioMeta(
    val horas: String,
    val minutos: String,
    val erro: ErroMeta?,
    val mudarHoras: (String) -> Unit,
    val mudarMinutos: (String) -> Unit,
    val salvar: () -> Unit,
)

@Composable
private fun formularioMeta(metaAtual: Int?, aoSalvar: (Int) -> Unit): FormularioMeta {
    var horas by rememberSaveable { mutableStateOf(metaAtual?.let { (it / 60).toString() }.orEmpty()) }
    var minutos by rememberSaveable { mutableStateOf(metaAtual?.let { "%02d".format(it % 60) }.orEmpty()) }
    var erro by rememberSaveable { mutableStateOf<ErroMeta?>(null) }

    fun limpar(texto: String) = texto.filter(Char::isDigit).take(2)

    return FormularioMeta(
        horas = horas,
        minutos = minutos,
        erro = erro,
        mudarHoras = { horas = limpar(it); erro = null },
        mudarMinutos = { minutos = limpar(it); erro = null },
        salvar = {
            when (val resultado = validarMeta(horas, minutos)) {
                is ResultadoMeta.Valida -> aoSalvar(resultado.minutos)
                is ResultadoMeta.Invalida -> erro = resultado.erro
            }
        },
    )
}

@Composable
private fun CamposMeta(form: FormularioMeta) {
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        CampoNumero(
            rotulo = stringResource(R.string.horas), valor = form.horas, exemplo = "0",
            erro = form.erro != null && form.erro != ErroMeta.MINUTOS,
            aoMudar = form.mudarHoras, acao = ImeAction.Next, aoConcluir = {},
            modifier = Modifier.weight(1f),
        )
        CampoNumero(
            rotulo = stringResource(R.string.minutos), valor = form.minutos, exemplo = "00",
            erro = form.erro != null,
            aoMudar = form.mudarMinutos, acao = ImeAction.Done, aoConcluir = form.salvar,
            modifier = Modifier.weight(1f),
        )
    }
    form.erro?.let { erro ->
        val texto = when (erro) {
            ErroMeta.VAZIA -> R.string.erro_meta_vazia
            ErroMeta.MINUTOS -> R.string.erro_meta_minutos
            ErroMeta.FAIXA -> R.string.erro_meta_faixa
        }
        Mensagem(stringResource(texto), modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun CampoNumero(
    rotulo: String,
    valor: String,
    exemplo: String,
    erro: Boolean,
    aoMudar: (String) -> Unit,
    acao: ImeAction,
    aoConcluir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interacao = remember { MutableInteractionSource() }
    val comFoco by interacao.collectIsFocusedAsState()
    val cores = MaterialTheme.colorScheme
    val estilo = MaterialTheme.typography.headlineLarge
    Column(modifier) {
        Text(rotulo, color = cores.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        BasicTextField(
            value = valor,
            onValueChange = aoMudar,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = rotulo },
            textStyle = estilo.copy(color = cores.onSurface),
            singleLine = true,
            cursorBrush = SolidColor(cores.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = acao),
            keyboardActions = KeyboardActions(onDone = { aoConcluir() }),
            interactionSource = interacao,
            decorationBox = { campo ->
                Box(Modifier.heightIn(min = 56.dp), contentAlignment = Alignment.CenterStart) {
                    if (valor.isEmpty()) Text(exemplo, color = cores.outline, style = estilo)
                    campo()
                }
            },
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (erro || comFoco) 2.dp else 1.dp)
                .background(if (erro) cores.error else if (comFoco) cores.primary else cores.outline),
        )
    }
}

/** Primeira meta. Obrigatório: não fecha ao tocar fora nem arrastando, e o voltar sai do app. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PainelDefinirMeta(aoSalvar: (Int) -> Unit) {
    val atividade: Activity? = LocalActivity.current
    val estado = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden },
    )
    ModalBottomSheet(
        onDismissRequest = {},
        sheetState = estado,
        sheetGesturesEnabled = false,
        dragHandle = null,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false),
    ) {
        BackHandler { atividade?.finish() }
        val form = formularioMeta(null, aoSalvar)
        Column(
            Modifier
                .fillMaxHeight(0.93f)
                .imePadding()
                .padding(horizontal = 32.dp),
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(Modifier.height(16.dp))
                // Com o teclado aberto o mascote sai, para os campos caberem.
                if (!WindowInsets.isImeVisible) {
                    val comErro = form.erro != null
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(212.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Mascote(
                            if (comErro) R.drawable.hipnos_confuso else R.drawable.hipnos_cabeca,
                            if (comErro) 180.dp else 120.dp,
                        )
                    }
                }
                Text(stringResource(R.string.definir_meta), style = MaterialTheme.typography.headlineLarge)
                Text(
                    stringResource(R.string.definir_meta_pergunta),
                    Modifier.padding(top = 4.dp, bottom = 28.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                CamposMeta(form)
            }
            BotaoPrincipal(stringResource(R.string.salvar_meta), form.salvar)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainelMinhaMeta(metaAtual: Int, aoSalvar: (Int) -> Unit, aoFechar: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = aoFechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        val form = formularioMeta(metaAtual, aoSalvar)
        Column(
            Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 32.dp, end = 32.dp, bottom = 16.dp),
        ) {
            Text(stringResource(R.string.minha_meta), style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(20.dp))
            CamposMeta(form)
            Spacer(Modifier.height(40.dp))
            BotaoPrincipal(stringResource(R.string.salvar_meta), form.salvar)
        }
    }
}
