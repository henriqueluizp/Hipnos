package com.hipnos.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hipnos.app.R
import com.hipnos.app.domain.Noite
import com.hipnos.app.domain.duracaoMinutos
import com.hipnos.app.domain.formatarDuracao
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoHora(titulo: String, inicial: LocalTime, aoEscolher: (LocalTime) -> Unit, aoCancelar: () -> Unit) {
    val estado = rememberTimePickerState(inicial.hour, inicial.minute, is24Hour = true)
    val cores = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo, style = MaterialTheme.typography.bodyMedium, color = cores.onSurfaceVariant) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TimeInput(
                    estado,
                    colors = TimePickerDefaults.colors(
                        timeSelectorSelectedContainerColor = cores.surfaceContainerLow,
                        timeSelectorUnselectedContainerColor = cores.surfaceContainerLow,
                        timeSelectorSelectedContentColor = cores.onSurface,
                        timeSelectorUnselectedContentColor = cores.onSurface,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { aoEscolher(LocalTime.of(estado.hour, estado.minute)) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text(stringResource(R.string.cancelar)) } },
    )
}

/** Calendário sem datas futuras. O DatePicker trabalha sempre em UTC. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoData(atual: LocalDate, aoEscolher: (LocalDate) -> Unit, aoCancelar: () -> Unit) {
    val hoje = LocalDate.now()
    val semFuturo = remember(hoje) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= hoje.emMillis()
            override fun isSelectableYear(year: Int) = year <= hoje.year
        }
    }
    val estado = rememberDatePickerState(initialSelectedDateMillis = atual.emMillis(), selectableDates = semFuturo)
    val cores = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    DatePickerDialog(
        onDismissRequest = aoCancelar,
        colors = cores,
        confirmButton = {
            TextButton(onClick = {
                val millis = estado.selectedDateMillis
                if (millis == null) aoCancelar() else aoEscolher(millis.emData())
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text(stringResource(R.string.cancelar)) } },
    ) {
        DatePicker(
            estado,
            Modifier.verticalScroll(rememberScrollState()),
            title = {
                Text(stringResource(R.string.titulo_data), Modifier.padding(start = 24.dp, top = 16.dp))
            },
            showModeToggle = false,
            colors = cores,
        )
    }
}

private const val MILLIS_DO_DIA = 86_400_000L

private fun LocalDate.emMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.emData() = LocalDate.ofEpochDay(this / MILLIS_DO_DIA)

@Composable
fun DialogoSubstituir(
    salva: Noite,
    dormiu: LocalTime,
    acordou: LocalTime,
    data: String,
    aoSubstituir: () -> Unit,
    aoCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(stringResource(R.string.substituir_titulo), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(data, Modifier.padding(bottom = 12.dp))
                LinhaComparada(
                    stringResource(R.string.salva),
                    stringResource(
                        R.string.resumo_noite,
                        salva.dormiu.comoTexto(), salva.acordou.comoTexto(), formatarDuracao(salva.minutos),
                    ),
                )
                LinhaComparada(
                    stringResource(R.string.nova),
                    stringResource(
                        R.string.resumo_noite,
                        dormiu.comoTexto(), acordou.comoTexto(),
                        formatarDuracao(duracaoMinutos(dormiu, acordou) ?: 0),
                    ),
                )
            }
        },
        confirmButton = { TextButton(onClick = aoSubstituir) { Text(stringResource(R.string.substituir)) } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text(stringResource(R.string.cancelar)) } },
    )
}

@Composable
private fun LinhaComparada(rotulo: String, valor: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Text(rotulo, Modifier.padding(end = 12.dp))
        Text(valor, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
    }
}
