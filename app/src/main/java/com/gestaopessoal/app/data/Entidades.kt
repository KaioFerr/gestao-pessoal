package com.gestaopessoal.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "categorias", indices = [Index(value = ["nome"], unique = true)])
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    /** Cor em ARGB, ex.: 0xFF4CAF50 */
    val cor: Long,
)

@Entity(
    tableName = "contas",
    foreignKeys = [
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["id"],
            childColumns = ["categoriaId"],
            onDelete = ForeignKey.RESTRICT,
        )
    ],
    indices = [Index("categoriaId"), Index("vencimento")],
)
data class Conta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val descricao: String,
    /** Valor em centavos para evitar erros de ponto flutuante. */
    val valorCentavos: Long,
    /** Data de vencimento como epochDay (LocalDate.toEpochDay()). */
    val vencimento: Long,
    val categoriaId: Long,
    val paga: Boolean = false,
    val observacao: String = "",
)

data class ContaComCategoria(
    @Embedded val conta: Conta,
    @Relation(parentColumn = "categoriaId", entityColumn = "id")
    val categoria: Categoria,
)
