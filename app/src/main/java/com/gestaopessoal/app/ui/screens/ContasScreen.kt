package com.gestaopessoal.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gestaopessoal.app.data.ContaComCategoria
import com.gestaopessoal.app.ui.MainViewModel
import com.gestaopessoal.app.ui.TotaisMes
import com.gestaopessoal.app.ui.theme.VerdePago
import com.gestaopessoal.app.ui.theme.VermelhoAtraso
import com.gestaopessoal.app.util.formatarData
import com.gestaopessoal.app.util.formatarMoeda
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContasScreen(
    vm: MainViewModel,
    onNovaConta: () -> Unit,
    onEditarConta: (Long) -> Unit,
) {
    val mes by vm.mes.collectAsStateWithLifecycle()
    val contas by vm.contasFiltradas.collectAsStateWithLifecycle()
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val filtro by vm.filtroCategoria.collectAsStateWithLifecycle()
    val totais by vm.totais.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Minhas contas") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNovaConta) {
                Icon(Icons.Filled.Add, contentDescription = "Nova conta")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            SeletorMes(mes, vm::mesAnterior, vm::proximoMes, Modifier.padding(horizontal = 8.dp))
            CartaoTotais(totais, Modifier.padding(horizontal = 16.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = filtro == null,
                        onClick = { vm.filtrarCategoria(null) },
                        label = { Text("Todas") },
                    )
                }
                items(categorias, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filtro == cat.id,
                        onClick = { vm.filtrarCategoria(if (filtro == cat.id) null else cat.id) },
                        label = { Text(cat.nome) },
                        leadingIcon = { PontoCor(cat.cor) },
                    )
                }
            }

            if (contas.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Nenhuma conta neste mês.\nToque em + para adicionar.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(contas, key = { it.conta.id }) { item ->
                        ItemConta(
                            item = item,
                            onClick = { onEditarConta(item.conta.id) },
                            onAlternarPaga = { vm.alternarPaga(item.conta) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoTotais(totais: TotaisMes, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ValorRotulado("Total", totais.total, MaterialTheme.colorScheme.onSurface)
            ValorRotulado("Pago", totais.pago, VerdePago)
            ValorRotulado("Pendente", totais.pendente, VermelhoAtraso)
        }
    }
}

@Composable
private fun ValorRotulado(rotulo: String, centavos: Long, cor: Color) {
    Column {
        Text(rotulo, style = MaterialTheme.typography.labelMedium)
        Text(formatarMoeda(centavos), style = MaterialTheme.typography.titleSmall, color = cor)
    }
}

@Composable
private fun ItemConta(
    item: ContaComCategoria,
    onClick: () -> Unit,
    onAlternarPaga: () -> Unit,
) {
    val conta = item.conta
    val atrasada = !conta.paga && conta.vencimento < LocalDate.now().toEpochDay()

    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = conta.paga, onCheckedChange = { onAlternarPaga() })
            Column(Modifier.weight(1f)) {
                Text(
                    conta.descricao,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (conta.paga) TextDecoration.LineThrough else null,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PontoCor(item.categoria.cor, tamanho = 8.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${item.categoria.nome} · vence ${formatarData(conta.vencimento)}" +
                            if (atrasada) " · ATRASADA" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (atrasada) VermelhoAtraso else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                formatarMoeda(conta.valorCentavos),
                style = MaterialTheme.typography.titleMedium,
                color = if (conta.paga) VerdePago else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
