package com.example.appreceitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appreceitas.ui.AppNavHost
import com.example.appreceitas.viewmodel.MainViewModel
import com.example.appreceitas.viewmodel.MainViewModelFactory

// MainActivity é a Activity principal do app. Ela inicializa o ViewModel e carrega a UI via Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent define o conteúdo da Activity usando Jetpack Compose
        setContent {

            // Cria uma factory para poder instanciar o ViewModel passando o contexto
            val factory = MainViewModelFactory(applicationContext)

            // Obtém o ViewModel usando a factory (perfeito para injeção de dependência manual)
            val vm: MainViewModel = viewModel(factory = factory)

            // Carrega o NavHost que controla todas as telas da aplicação
            AppNavHost(vm = vm)
        }
    }
}