package com.gestaopessoal.app

import android.app.Application
import com.gestaopessoal.app.data.AppDatabase
import com.gestaopessoal.app.data.Repositorio

class GestaoApp : Application() {
    val repositorio: Repositorio by lazy { Repositorio(AppDatabase.criar(this)) }
}
