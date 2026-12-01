package com.gestaopessoal.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {
    @Query("SELECT * FROM categorias ORDER BY nome COLLATE NOCASE")
    fun observarTodas(): Flow<List<Categoria>>

    @Insert
    suspend fun inserir(categoria: Categoria): Long

    @Update
    suspend fun atualizar(categoria: Categoria)

    @Delete
    suspend fun excluir(categoria: Categoria)

    @Query("SELECT COUNT(*) FROM contas WHERE categoriaId = :categoriaId")
    suspend fun contarContas(categoriaId: Long): Int
}

@Dao
interface ContaDao {
    @Transaction
    @Query(
        "SELECT * FROM contas WHERE vencimento BETWEEN :inicio AND :fim " +
            "ORDER BY paga ASC, vencimento ASC, descricao COLLATE NOCASE"
    )
    fun observarPorPeriodo(inicio: Long, fim: Long): Flow<List<ContaComCategoria>>

    @Query("SELECT * FROM contas WHERE id = :id")
    suspend fun buscar(id: Long): Conta?

    @Upsert
    suspend fun salvar(conta: Conta)

    @Delete
    suspend fun excluir(conta: Conta)

    @Query("UPDATE contas SET paga = :paga WHERE id = :id")
    suspend fun marcarPaga(id: Long, paga: Boolean)
}
