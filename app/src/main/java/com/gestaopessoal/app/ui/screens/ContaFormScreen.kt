package com.gestaopessoal.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gestaopessoal.app.data.Categoria
import com.gestaopessoal.app.data.Conta
import com.gestaopessoal.app.ui.MainViewModel
import com.gestaopessoal.app.util.centavosParaTexto
import com.gestaopessoal.app.util.formatarData
import com.gestaopessoal.app.util.textoParaCentavos
import java.time.LocalDate

private const val MILLIS_POR_DIA = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContaFormScreen(
    vm: MainViewModel,
    contaId: Long?,
    onVoltar: () -> Unit,
) {
    val categorias by vm.categorias.collectAsStateWithLifecycle()
    val mesSelecionado by vm.mes.collectAsStateWithLifecycle()

    var original by rememberSaveable { mutableStateOf<Long?>(null) } // id da conta em edição
    var carregado by rememberSaveable { mutableStateOf(contaId == null) }
    var descricao by rememberSaveable { mutableStateOf("") }
    var valorTexto by rememberSaveable { mutableStateOf("") }
    var categoriaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var vencimento by rememberSaveable {
        val hoje = LocalDate.now()
        val dia = minOf(hoje.dayOfMonth, mesSelecionado.lengthOfMonth())
        mutableStateOf(mesSelecionado.atDay(dia).toEpochDay())
    }
    var paga by rememberSaveable { mutableStateOf(false) }
    var observacao by rememberSaveable { mutableStateOf("") }
    var mostrarErros by rememberSaveable { mutableStateOf(false) }
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }
    var confirmarExclusao by rememberSaveable { mutableStateOf(false) }

    // Carrega a conta ao editar (apenas uma vez, sobrevive a rotação).
    LaunchedEffect(contaId) {
        if (contaId != null && !carregado) {
            vm.buscarConta(contaId)?.let { c ->
                original = c.id
                descricao = c.descricao
                valorTexto = centavosParaTexto(c.valorCentavos)
                categoriaId = c.categoriaId
                vencimento = c.vencimento
                paga = c.paga
                observacao = c.observacao
            }
            carregado = true
        }
    }
    // Nova conta: pré-seleciona a categoria filtrada ou a primeira disponível.
    LaunchedEffect(categorias) {
        if (contaId == null && categoriaId == null && categorias.isNotEmpty()) {
            categoriaId = vm.filtroCategoria.value ?: categorias.first().id
        }
    }

    val valorCentavos = textoParaCentavos(valorTexto)
    val descricaoValida = descricao.isNotBlank()
    val valorValido = valorCentavos != null && valorCentavos > 0
    val categoriaValida = categorias.any { it.id == categoriaId }

    fun montarConta() = Conta(
        id = original ?: 0,
        descricao = descricao.trim(),
        valorCentavos = valorCentavos ?: 0,
        vencimento = vencimento,
        categoriaId = categoriaId ?: 0,
        paga = paga,
        observacao = observacao.trim(),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contaId == null) "Nova conta" else "Editar conta") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (original != null) {
                        IconButton(onClick = { confirmarExclusao = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Excluir")
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (!carregado) return@Scaffold

        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = descricao,
                onValueChange = { descricao = it },
                label = { Text("Descrição") },
                singleLine = true,
                isError = mostrarErros && !descricaoValida,
                supportingText = if (mostrarErros && !descricaoValida) {
                    { Text("Informe a descrição") }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = valorTexto,
                onValueChange = { novo -> valorTexto = novo.filter { it.isDigit() || it == ',' || it == '.' } },
                label = { Text("Valor (R$)") },
                placeholder = { Text("0,00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = mostrarErros && !valorValido,
                supportingText = if (mostrarErros && !valorValido) {
                    { Text("Informe um valor maior que zero") }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )

            SeletorCategoria(
                categorias = categorias,
                selecionada = categoriaId,
                onSelecionar = { categoriaId = it },
                erro = mostrarErros && !categoriaValida,
            )

            OutlinedTextField(
                value = formatarData(vencimento),
                onValueChange = {},
                readOnly = true,
                label = { Text("Vencimento") },
                trailingIcon = {
                    IconButton(onClick = { mostrarCalendario = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = "Escolher data")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = observacao,
                onValueChange = { observacao = it },
                label = { Text("Observação (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Conta paga", Modifier.weight(1f))
                Switch(checked = paga, onCheckedChange = { paga = it })
            }

            Row {
                TextButton(onClick = onVoltar) { Text("Cancelar") }
                Spacer(Modifier.weight(1f))
                Button(onClick = {
                    if (descricaoValida && valorValido && categoriaValida) {
                        vm.salvarConta(montarConta())
                        onVoltar()
                    } else {
                        mostrarErros = true
                    }
                }) { Text("Salvar") }
            }
        }
    }

    if (mostrarCalendario) {
        val estado = rememberDatePickerState(initialSelectedDateMillis = vencimento * MILLIS_POR_DIA)
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { vencimento = Math.floorDiv(it, MILLIS_POR_DIA) }
                    mostrarCalendario = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = estado)
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir conta?") },
            text = { Text("\"$descricao\" será removida permanentemente.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarExclusao = false
                    vm.excluirConta(montarConta())
                    onVoltar()
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorCategoria(
    categorias: List<Categoria>,
    selecionada: Long?,
    onSelecionar: (Long) -> Unit,
    erro: Boolean,
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    val atual = categorias.firstOrNull { it.id == selecionada }

    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = atual?.nome ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoria") },
            leadingIcon = atual?.let { { PontoCor(it.cor) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            isError = erro,
            supportingText = if (erro) {
                { Text("Escolha uma categoria") }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            categorias.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.nome) },
                    leadingIcon = { PontoCor(cat.cor) },
                    onClick = {
                        onSelecionar(cat.id)
                        expandido = false
                    },
                )
            }
        }
    }
}
