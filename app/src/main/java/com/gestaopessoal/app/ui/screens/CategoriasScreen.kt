package com.gestaopessoal.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gestaopessoal.app.data.Categoria
import com.gestaopessoal.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(vm: MainViewModel) {
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    var emEdicao by remember { mutableStateOf<Categoria?>(null) }
    var paraExcluir by remember { mutableStateOf<Categoria?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Categorias") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                emEdicao = Categoria(nome = "", cor = PALETA_CATEGORIAS.first())
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Nova categoria")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categorias, key = { it.id }) { cat ->
                Card(Modifier.fillMaxWidth().clickable { emEdicao = cat }) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PontoCor(cat.cor, tamanho = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(cat.nome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { paraExcluir = cat }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Excluir ${cat.nome}")
                        }
                    }
                }
            }
        }
    }

    emEdicao?.let { cat ->
        DialogoCategoria(
            inicial = cat,
            onDismiss = { emEdicao = null },
            onSalvar = {
                vm.salvarCategoria(it)
                emEdicao = null
            },
        )
    }

    paraExcluir?.let { cat ->
        AlertDialog(
            onDismissRequest = { paraExcluir = null },
            title = { Text("Excluir categoria?") },
            text = { Text("A categoria \"${cat.nome}\" será removida. Só é possível excluir categorias sem contas.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.excluirCategoria(cat)
                    paraExcluir = null
                }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { paraExcluir = null }) { Text("Cancelar") } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoCategoria(
    inicial: Categoria,
    onDismiss: () -> Unit,
    onSalvar: (Categoria) -> Unit,
) {
    var nome by remember { mutableStateOf(inicial.nome) }
    var cor by remember { mutableStateOf(inicial.cor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (inicial.id == 0L) "Nova categoria" else "Editar categoria") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PALETA_CATEGORIAS.forEach { opcao ->
                        val selecionada = opcao == cor
                        PontoCor(
                            cor = opcao,
                            tamanho = 32.dp,
                            modifier = Modifier
                                .then(
                                    if (selecionada) Modifier.border(
                                        BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface),
                                        CircleShape,
                                    ) else Modifier
                                )
                                .clickable { cor = opcao },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSalvar(inicial.copy(nome = nome, cor = cor)) },
                enabled = nome.isNotBlank(),
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
