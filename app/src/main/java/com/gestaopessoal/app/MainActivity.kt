package com.gestaopessoal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gestaopessoal.app.ui.MainViewModel
import com.gestaopessoal.app.ui.screens.CategoriasScreen
import com.gestaopessoal.app.ui.screens.ContaFormScreen
import com.gestaopessoal.app.ui.screens.ContasScreen
import com.gestaopessoal.app.ui.screens.ResumoScreen
import com.gestaopessoal.app.ui.theme.GestaoPessoalTheme

private enum class Aba(val rota: String, val titulo: String, val icone: ImageVector) {
    CONTAS("contas", "Contas", Icons.AutoMirrored.Filled.List),
    RESUMO("resumo", "Resumo", Icons.Filled.Info),
    CATEGORIAS("categorias", "Categorias", Icons.Filled.Edit),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestaoPessoalTheme {
                App()
            }
        }
    }
}

@Composable
private fun App(vm: MainViewModel = viewModel(factory = MainViewModel.Factory)) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val entrada by nav.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val mostrarBarra = Aba.entries.any { aba -> destino?.hierarchy?.any { it.route == aba.rota } == true }

    LaunchedEffect(Unit) {
        vm.mensagens.collect { snackbar.showSnackbar(it) }
    }

    // Insets do sistema ficam a cargo dos Scaffolds de cada tela (TopAppBar/NavigationBar).
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    Aba.entries.forEach { aba ->
                        NavigationBarItem(
                            selected = destino?.hierarchy?.any { it.route == aba.rota } == true,
                            onClick = {
                                nav.navigate(aba.rota) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(aba.icone, contentDescription = null) },
                            label = { Text(aba.titulo) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Aba.CONTAS.rota,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Aba.CONTAS.rota) {
                ContasScreen(
                    vm = vm,
                    onNovaConta = { nav.navigate("conta/-1") },
                    onEditarConta = { id -> nav.navigate("conta/$id") },
                )
            }
            composable(Aba.RESUMO.rota) { ResumoScreen(vm) }
            composable(Aba.CATEGORIAS.rota) { CategoriasScreen(vm) }
            composable(
                route = "conta/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStack ->
                val id = backStack.arguments?.getLong("id") ?: -1L
                ContaFormScreen(
                    vm = vm,
                    contaId = id.takeIf { it > 0 },
                    onVoltar = { nav.popBackStack() },
                )
            }
        }
    }
}
