package com.gestaopessoal.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gestaopessoal.app.ui.MainViewModel
import com.gestaopessoal.app.ui.ResumoCategoria
import com.gestaopessoal.app.util.formatarMoeda

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumoScreen(vm: MainViewModel) {
    val mes by vm.mes.collectAsStateWithLifecycle()
    val resumo by vm.resumoPorCategoria.collectAsStateWithLifecycle()
    val totalGeral = resumo.sumOf { it.total }

    Scaffold(topBar = { TopAppBar(title = { Text("Resumo por categoria") }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            SeletorMes(mes, vm::mesAnterior, vm::proximoMes, Modifier.padding(horizontal = 8.dp))
            Text(
                "Total do mês: ${formatarMoeda(totalGeral)}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            if (resumo.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sem contas neste mês.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(resumo, key = { it.categoria.id }) { item ->
                        LinhaResumo(item, totalGeral)
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaResumo(item: ResumoCategoria, totalGeral: Long) {
    val fracao = if (totalGeral > 0) item.total.toFloat() / totalGeral else 0f
    val percentual = (fracao * 100).toInt()

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PontoCor(item.categoria.cor)
                Spacer(Modifier.width(8.dp))
                Text(item.categoria.nome, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(formatarMoeda(item.total), style = MaterialTheme.typography.titleMedium)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fracao)
                        .background(Color(item.categoria.cor))
                )
            }
            Text(
                "$percentual% do mês · ${item.quantidade} conta(s) · pago ${formatarMoeda(item.pago)}" +
                    " · pendente ${formatarMoeda(item.total - item.pago)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
