package com.gestaopessoal.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gestaopessoal.app.GestaoApp
import com.gestaopessoal.app.data.Categoria
import com.gestaopessoal.app.data.Conta
import com.gestaopessoal.app.data.ContaComCategoria
import com.gestaopessoal.app.data.Repositorio
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class TotaisMes(
    val total: Long = 0,
    val pago: Long = 0,
) {
    val pendente: Long get() = total - pago
}

data class ResumoCategoria(
    val categoria: Categoria,
    val total: Long,
    val pago: Long,
    val quantidade: Int,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repo: Repositorio) : ViewModel() {

    private val _mes = MutableStateFlow(YearMonth.now())
    val mes: StateFlow<YearMonth> = _mes.asStateFlow()

    private val _filtroCategoria = MutableStateFlow<Long?>(null)
    val filtroCategoria: StateFlow<Long?> = _filtroCategoria.asStateFlow()

    private val _mensagens = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val mensagens: SharedFlow<String> = _mensagens

    val categorias: StateFlow<List<Categoria>> = repo.categorias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val contasDoMes: StateFlow<List<ContaComCategoria>> = _mes
        .flatMapLatest { repo.contasDoMes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val contasFiltradas: StateFlow<List<ContaComCategoria>> =
        combine(contasDoMes, _filtroCategoria) { contas, filtro ->
            if (filtro == null) contas else contas.filter { it.conta.categoriaId == filtro }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totais: StateFlow<TotaisMes> = contasFiltradas
        .map { contas ->
            TotaisMes(
                total = contas.sumOf { it.conta.valorCentavos },
                pago = contas.filter { it.conta.paga }.sumOf { it.conta.valorCentavos },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TotaisMes())

    val resumoPorCategoria: StateFlow<List<ResumoCategoria>> = contasDoMes
        .map { contas ->
            contas.groupBy { it.categoria }
                .map { (categoria, itens) ->
                    ResumoCategoria(
                        categoria = categoria,
                        total = itens.sumOf { it.conta.valorCentavos },
                        pago = itens.filter { it.conta.paga }.sumOf { it.conta.valorCentavos },
                        quantidade = itens.size,
                    )
                }
                .sortedByDescending { it.total }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun mesAnterior() = _mes.update { it.minusMonths(1) }
    fun proximoMes() = _mes.update { it.plusMonths(1) }
    fun filtrarCategoria(id: Long?) { _filtroCategoria.value = id }

    suspend fun buscarConta(id: Long): Conta? = repo.buscarConta(id)

    fun salvarConta(conta: Conta) = viewModelScope.launch {
        repo.salvarConta(conta)
        _mensagens.emit("Conta salva")
    }

    fun excluirConta(conta: Conta) = viewModelScope.launch {
        repo.excluirConta(conta)
        _mensagens.emit("Conta excluída")
    }

    fun alternarPaga(conta: Conta) = viewModelScope.launch {
        repo.marcarPaga(conta.id, !conta.paga)
    }

    fun salvarCategoria(categoria: Categoria) = viewModelScope.launch {
        val nome = categoria.nome.trim()
        if (nome.isEmpty()) {
            _mensagens.emit("Informe um nome para a categoria")
            return@launch
        }
        try {
            repo.salvarCategoria(categoria.copy(nome = nome))
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            _mensagens.emit("Já existe uma categoria chamada \"$nome\"")
        }
    }

    fun excluirCategoria(categoria: Categoria) = viewModelScope.launch {
        if (repo.excluirCategoria(categoria)) {
            if (_filtroCategoria.value == categoria.id) _filtroCategoria.value = null
            _mensagens.emit("Categoria excluída")
        } else {
            _mensagens.emit("\"${categoria.nome}\" possui contas. Mova ou exclua as contas antes.")
        }
    }

    private inline fun <T> MutableStateFlow<T>.update(f: (T) -> T) { value = f(value) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GestaoApp
                MainViewModel(app.repositorio)
            }
        }
    }
}
