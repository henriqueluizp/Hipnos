package com.hipnos.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.time.LocalDate

private object Rotas {
    const val BOAS_VINDAS = "boas-vindas"
    const val HOJE = "hoje"
    const val REGISTRAR = "registrar/{${RegistrarViewModel.DATA}}?${RegistrarViewModel.EDITAR}={${RegistrarViewModel.EDITAR}}"

    fun registrar(data: LocalDate, editar: Boolean) = "registrar/$data?${RegistrarViewModel.EDITAR}=$editar"
}

@Composable
fun HipnosApp(modelo: HipnosViewModel = viewModel()) {
    val navegacao = rememberNavController()
    val meta by modelo.meta.collectAsStateWithLifecycle()
    val boasVindasVistas by modelo.boasVindasVistas.collectAsStateWithLifecycle()
    val inicio = remember { if (meta == null) Rotas.BOAS_VINDAS else Rotas.HOJE }

    LifecycleResumeEffect(Unit) {
        modelo.atualizarHoje()
        onPauseOrDispose {}
    }

    NavHost(navegacao, startDestination = inicio) {
        composable(Rotas.BOAS_VINDAS) {
            TelaBoasVindas(
                painelAberto = boasVindasVistas && meta == null,
                aoComecar = modelo::marcarBoasVindas,
                aoSalvarMeta = { minutos ->
                    modelo.salvarMeta(minutos)
                    navegacao.navigate(Rotas.HOJE) { popUpTo(Rotas.BOAS_VINDAS) { inclusive = true } }
                },
            )
        }
        composable(Rotas.HOJE) {
            TelaHoje(
                modelo = modelo,
                aoRegistrar = { data, editar ->
                    navegacao.navigate(Rotas.registrar(data, editar)) { launchSingleTop = true }
                },
            )
        }
        composable(
            Rotas.REGISTRAR,
            arguments = listOf(
                navArgument(RegistrarViewModel.DATA) { type = NavType.StringType },
                navArgument(RegistrarViewModel.EDITAR) {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) {
            // Só volta uma vez, mesmo com toque duplo na seta.
            val voltar = { if (navegacao.currentDestination?.route == Rotas.REGISTRAR) navegacao.popBackStack() }
            TelaRegistrar(
                aoVoltar = { voltar() },
                aoGravar = { aviso ->
                    modelo.anunciarNoite(aviso)
                    voltar()
                },
            )
        }
    }
}
