package com.gestaopessoal.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Categoria::class, Conta::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoriaDao(): CategoriaDao
    abstract fun contaDao(): ContaDao

    companion object {
        private val CATEGORIAS_PADRAO = listOf(
            "Moradia" to 0xFF5C6BC0,
            "Alimentação" to 0xFFEF6C00,
            "Transporte" to 0xFF00897B,
            "Saúde" to 0xFFE53935,
            "Educação" to 0xFF8E24AA,
            "Lazer" to 0xFFFDD835,
            "Assinaturas" to 0xFF3949AB,
            "Outros" to 0xFF757575,
        )

        fun criar(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "gestao_pessoal.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        CATEGORIAS_PADRAO.forEach { (nome, cor) ->
                            db.execSQL(
                                "INSERT INTO categorias (nome, cor) VALUES (?, ?)",
                                arrayOf(nome, cor),
                            )
                        }
                    }
                })
                .build()
    }
}
