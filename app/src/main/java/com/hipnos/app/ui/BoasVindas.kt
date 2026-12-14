package com.hipnos.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hipnos.app.R

@Composable
fun TelaBoasVindas(painelAberto: Boolean, aoComecar: () -> Unit, aoSalvarMeta: (Int) -> Unit) {
    Scaffold(
        bottomBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BotaoPrincipal(stringResource(R.string.definir_meta), aoComecar, Modifier.widthIn(min = 200.dp))
            }
        },
    ) { margem ->
        Column(
            Modifier
                .fillMaxWidth()
                .padding(margem)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Spacer(Modifier.height(72.dp))
            Mascote(R.drawable.hipnos_acenando, 300.dp, descricao = stringResource(R.string.descricao_mascote))
            Spacer(Modifier.height(32.dp))
            Text(
                stringResource(R.string.boas_titulo),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.boas_texto),
                Modifier.padding(top = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
    if (painelAberto) PainelDefinirMeta(aoSalvarMeta)
}
