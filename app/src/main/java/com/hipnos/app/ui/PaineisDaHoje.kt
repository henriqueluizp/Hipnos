package com.hipnos.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hipnos.app.R
import com.hipnos.app.domain.Noite
import com.hipnos.app.domain.formatarDiferenca
import com.hipnos.app.domain.formatarDuracao
import kotlinx.coroutines.delay

private const val TEMPO_DO_AVISO = 4_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainelDetalhe(noite: Noite, meta: Int, aoEditar: () -> Unit, aoFechar: () -> Unit) {
    val dia = stringArrayResource(R.array.dias_curtos)[noite.data.dayOfWeek.value - 1]
    val mes = stringArrayResource(R.array.meses)[noite.data.monthValue - 1].take(3)
    val diferenca = noite.minutos - meta
    ModalBottomSheet(
        onDismissRequest = aoFechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 32.dp, end = 32.dp, bottom = 16.dp),
        ) {
            Text(
                "$dia, ${noite.data.dayOfMonth} de $mes.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                formatarDuracao(noite.minutos),
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.displayMedium,
            )
            Text(
                stringResource(R.string.intervalo, noite.dormiu.comoTexto(), noite.acordou.comoTexto()),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                when {
                    diferenca < 0 -> stringResource(R.string.detalhe_abaixo, formatarDiferenca(diferenca))
                    diferenca > 0 -> stringResource(R.string.detalhe_acima, formatarDiferenca(diferenca))
                    else -> stringResource(R.string.na_meta)
                },
                Modifier.padding(top = 4.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(32.dp))
            BotaoPrincipal(stringResource(R.string.editar), aoEditar)
        }
    }
}

/** Some sozinho depois de 4 segundos, ou com um toque. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainelNoiteSalva(aviso: NoiteGravada, aoFechar: () -> Unit) {
    LaunchedEffect(aviso) {
        delay(TEMPO_DO_AVISO)
        aoFechar()
    }
    ModalBottomSheet(
        onDismissRequest = aoFechar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = aoFechar)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Mascote(R.drawable.hipnos_acordado, 220.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(if (aviso.atualizada) R.string.noite_atualizada else R.string.noite_salva),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                stringResource(R.string.de_sono, formatarDuracao(aviso.minutos)),
                Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
