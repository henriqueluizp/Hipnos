package com.hipnos.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hipnos.app.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val FormatoHora = DateTimeFormatter.ofPattern("HH:mm")

fun LocalTime.comoTexto(): String = format(FormatoHora)

@Composable
fun BotaoPrincipal(texto: String, aoTocar: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    Button(onClick = aoTocar, modifier = modifier.heightIn(min = 52.dp)) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** O mascote é decorativo, menos nas Boas-vindas, onde recebe [descricao]. */
@Composable
fun Mascote(@DrawableRes imagem: Int, tamanho: Dp, modifier: Modifier = Modifier, descricao: String? = null) {
    Image(painterResource(imagem), descricao, modifier.size(tamanho))
}

/** Linha de erro ou aviso: ícone e frase, para não depender só da cor. */
@Composable
fun Mensagem(texto: String, cor: Color = MaterialTheme.colorScheme.error, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(painterResource(R.drawable.ic_alerta), contentDescription = null, Modifier.size(20.dp), tint = cor)
        Text(texto, color = cor, style = MaterialTheme.typography.bodyMedium)
    }
}
