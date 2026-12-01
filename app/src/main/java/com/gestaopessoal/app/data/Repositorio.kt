package com.gestaopessoal.app.data

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

class Repositorio(private val db: AppDatabase) {
    private val categoriaDao = db.categoriaDao()
    private val contaDao = db.contaDao()

    val categorias: Flow<List<Categoria>> = categoriaDao.observarTodas()

    fun contasDoMes(mes: YearMonth): Flow<List<ContaComCategoria>> =
        contaDao.observarPorPeriodo(
            mes.atDay(1).toEpochDay(),
            mes.atEndOfMonth().toEpochDay(),
        )

    suspend fun buscarConta(id: Long): Conta? = contaDao.buscar(id)
    suspend fun salvarConta(conta: Conta) = contaDao.salvar(conta)
    suspend fun excluirConta(conta: Conta) = contaDao.excluir(conta)
    suspend fun marcarPaga(id: Long, paga: Boolean) = contaDao.marcarPaga(id, paga)

    suspend fun salvarCategoria(categoria: Categoria) {
        if (categoria.id == 0L) categoriaDao.inserir(categoria) else categoriaDao.atualizar(categoria)
    }

    /** Retorna false se a categoria ainda possui contas vinculadas. */
    suspend fun excluirCategoria(categoria: Categoria): Boolean {
        if (categoriaDao.contarContas(categoria.id) > 0) return false
        categoriaDao.excluir(categoria)
        return true
    }
}
